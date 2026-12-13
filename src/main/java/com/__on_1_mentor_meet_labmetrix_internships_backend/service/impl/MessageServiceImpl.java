package com.__on_1_mentor_meet_labmetrix_internships_backend.service.impl;
import java.util.*;
import java.time.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.oauth2.jwt.Jwt;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.repository.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.service.*;
import com.mongodb.DuplicateKeyException;
import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.ServiceViews.*;
@Service
@Slf4j
public class MessageServiceImpl implements MessageService {
    private final MessageRepository repo;
    private final SessionGuard guard;
    private final MongoTemplate mongo;
    private final StringRedisTemplate redis;
    private final MessageRepository messageRepository;

    private final MentorSessionRepository sessionRepository;

    private final MessageSequenceService sequenceService;
    @Autowired
    public MessageServiceImpl(MessageRepository repo, SessionGuard guard, MongoTemplate mongo,
			StringRedisTemplate redis, MessageRepository messageRepository, MentorSessionRepository sessionRepository,
			MessageSequenceService sequenceService) {
		super();
		this.repo = repo;
		this.guard = guard;
		this.mongo = mongo;
		this.redis = redis;
		this.messageRepository = messageRepository;
		this.sessionRepository = sessionRepository;
		this.sequenceService = sequenceService;
	}
	private Logger log = LoggerFactory.getLogger(MessageServiceImpl.class);
	private Chat view(Message m) {
        return new Chat(m.getId(),m.getSessionId(),m.getSenderId(),m.getSenderRole(),m.getClientMsgId(),m.getSequence(),m.getType(),m.getLanguage(),m.getContent(),m.getCreatedAt());
    }
    @Transactional 
    public Chat send(UUID session,UUID clientId,MessageType type,CodeLanguage language,String content,Jwt jwt) {
        try {
            guard.check(session,jwt,true,true);
            if(clientId==null||type==null||type==MessageType.SYSTEM||content==null||content.isBlank()||content.getBytes(java.nio.charset.StandardCharsets.UTF_8).length>20000||(type==MessageType.CODE)!=(language!=null)||content.indexOf(0)>=0)throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
            UUID sender=guard.id(jwt);
            Role role=guard.role(jwt);
            String rate="mm:rate:"+role+":"+sender+":"+Instant.now().getEpochSecond()/60;
            Long count=redis.execute(new org.springframework.data.redis.core.script.DefaultRedisScript<Long>("local n=redis.call('incr',KEYS[1]); if n==1 then redis.call('expire',KEYS[1],120) end; return n",Long.class),List.of(rate));
            if(count==null||count>60) {
                log.warn("Chat rate limit reached");
                throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS);
            }
            var old=repo.findBySessionIdAndSenderRoleAndSenderIdAndClientMsgId(session,role,sender,clientId);
            if(old.isPresent()) {
                log.debug("Chat retry detected");
                return retry(old.get(),type,language,content);
            }
            long seq=repo.findFirstBySessionIdOrderBySequenceDesc(session).map(Message::getSequence).orElse(0L)+1;
            var m=new Message();
            m.setSessionId(session);
            m.setSenderId(sender);
            m.setSenderRole(role);
            m.setClientMsgId(clientId);
            m.setSequence(seq);
            m.setType(type);
            m.setLanguage(language);
            m.setContent(content);
            m.setCreatedAt(Instant.now());
            try {
                var saved=repo.insert(m);
                log.debug("Chat inserted | sequence={}",seq);
                return view(saved);
            }
            catch(org.springframework.dao.DuplicateKeyException e) {
                log.debug("Chat insert encountered unique constraint");
                return repo.findBySessionIdAndSenderRoleAndSenderIdAndClientMsgId(session,role,sender,clientId).map(x->retry(x,type,language,content)).orElseThrow(()->e);
            }
        }
        catch(ResponseStatusException ex) {
            if(ex.getStatusCode().value()>=500) {
                log.error("send failed | status={}",ex.getStatusCode().value());
            }
            else {
                log.debug("send rejected | status={}",ex.getStatusCode().value());
            }
            throw ex;
        }
        catch(RuntimeException ex) {
            log.error("send failed | exceptionType={}",ex.getClass().getSimpleName());
            throw ex;
        }
    }
    private Chat retry(Message m,MessageType t,CodeLanguage l,String c) {
        if(m.getType()!=t||m.getLanguage()!=l||!Objects.equals(m.getContent(),c))throw new ResponseStatusException(HttpStatus.CONFLICT);
        return view(m);
    }
    @Transactional(readOnly=true) 
    public List<Chat> history(UUID session,long before,int limit,Jwt jwt) {
        try {
            guard.check(session,jwt,false,false);
            return repo.findBySessionIdAndSequenceLessThanOrderBySequenceDesc(session,before,PageRequest.of(0,Math.max(1,Math.min(100,limit)))).stream().map(this::view).toList();
        }
        catch(ResponseStatusException ex) {
            if(ex.getStatusCode().value()>=500) {
                log.error("history failed | status={}",ex.getStatusCode().value());
            }
            else {
                log.debug("history rejected | status={}",ex.getStatusCode().value());
            }
            throw ex;
        }
        catch(RuntimeException ex) {
            log.error("history failed | exceptionType={}",ex.getClass().getSimpleName());
            throw ex;
        }
    }
	@Override
	public Message sendMessage(MessageRequestDto request, Jwt jwt) {
		// TODO Auto-generated method stub

        UUID senderId = UUID.fromString(
            jwt.getClaimAsString("userId")
        );

        Role senderRole = Role.valueOf(
            jwt.getClaimAsString("role")
        );

        MentorSession session = sessionRepository
                .findById(request.getSessionId())
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Session not found"
                    )
                );

        // Validate session membership

        if (!session.isParticipant(
                senderId, senderRole)) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "You are not a session participant"
            );
        }

        // Validate message type

        if (request.getType() == MessageType.SYSTEM) {

            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "System messages cannot be sent by users"
            );
        }

        if (request.getType() == MessageType.CODE
                && request.getLanguage() == null) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Programming language is required"
            );
        }

        // Check for existing message before inserting

        var existingMessage = messageRepository
            .findBySessionIdAndSenderRoleAndSenderIdAndClientMsgId(
                request.getSessionId(),
                senderRole,
                senderId,
                request.getClientMsgId()
            );

        if (existingMessage.isPresent()) {

            return validateRetry(
                existingMessage.get(), request
            );
        }

        // Only allow new messages in active sessions

        if (session.getStatus() != SessionStatus.ACTIVE
                || session.isSessionExpired()) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Session is not active"
            );
        }

        long sequence = sequenceService.getNextSequence(
            request.getSessionId()
        );

        long sequence1 = sequenceService.getNextSequence(
                request.getSessionId()
        );

        Message message = new Message();

        message.setSessionId(request.getSessionId());
        message.setSenderId(senderId);
        message.setSenderRole(senderRole);
        message.setClientMsgId(request.getClientMsgId());
        message.setSequence(sequence1);
        message.setType(request.getType());
        message.setLanguage(request.getLanguage());
        message.setContent(request.getContent());
        message.setCreatedAt(Instant.now());

        try {

        	Message savedMessage = messageRepository.insert(message);
        	log.debug(
        		    "Message persisted | sequence={} | type={}",
        		    savedMessage.getSequence(),
        		    savedMessage.getType()
        		);
            return savedMessage;

        } catch (DuplicateKeyException ex) {

            // Handle concurrent retries

            return messageRepository
                .findBySessionIdAndSenderRoleAndSenderIdAndClientMsgId(
                    request.getSessionId(),
                    senderRole,
                    senderId,
                    request.getClientMsgId()
                )
                .map(existing ->
                    validateRetry(existing, request)
                )
                .orElseThrow(() -> ex);
        }
    }

    private Message validateRetry(
            Message existing,
            MessageRequestDto request) {

        if (!Objects.equals(
                    existing.getContent(),
                    request.getContent()
                )
                || existing.getType() != request.getType()
                || existing.getLanguage() != request.getLanguage()) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Message ID already used with different content"
            );
        }

        return existing;
    }
}
