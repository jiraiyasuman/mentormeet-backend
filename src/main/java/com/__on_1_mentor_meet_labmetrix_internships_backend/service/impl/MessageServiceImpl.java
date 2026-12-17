package com.__on_1_mentor_meet_labmetrix_internships_backend.service.impl;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.*;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.MessageRequestDto;
import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.ServiceViews.Chat;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.Message;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.repository.MessageRepository;
import com.__on_1_mentor_meet_labmetrix_internships_backend.service.*;

@Service
public class MessageServiceImpl implements MessageService {
    private static final DefaultRedisScript<Long> RATE = new DefaultRedisScript<>(
        "local n=redis.call('incr',KEYS[1]); if n==1 then redis.call('expire',KEYS[1],120) end; return n",
        Long.class);
    private final MessageRepository repository;
    private final SessionGuard guard;
    private final StringRedisTemplate redis;
    private final MessageSequenceService sequences;

    public MessageServiceImpl(MessageRepository repository, SessionGuard guard,
            StringRedisTemplate redis, MessageSequenceService sequences) {
        this.repository=repository; this.guard=guard; this.redis=redis; this.sequences=sequences;
    }
    private static Chat view(Message m) {
        return new Chat(m.getId(),m.getSessionId(),m.getSenderId(),m.getSenderRole(),
            m.getClientMsgId(),m.getSequence(),m.getType(),m.getLanguage(),m.getContent(),m.getCreatedAt());
    }
    private static void validate(UUID session, UUID clientId, MessageType type, CodeLanguage language, String content) {
        if (session==null || clientId==null || type==null || type==MessageType.SYSTEM ||
            content==null || content.isBlank() || content.indexOf(0)>=0 ||
            content.getBytes(StandardCharsets.UTF_8).length>20000 || (type==MessageType.CODE)!=(language!=null))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid message: use TEXT or CODE and at most 20000 UTF-8 bytes.");
    }
    private void rateLimit(UUID sender, Role role) {
        String key="mm:chat:rate:"+role+":"+sender+":"+Instant.now().getEpochSecond()/60;
        Long count;
        try { count=redis.execute(RATE,List.of(key)); }
        catch (DataAccessException ex) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Chat rate limiter unavailable.");
        }
        if(count==null) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Chat rate limiter unavailable.");
        if(count>60) throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,"Chat rate limit reached. Please wait.");
    }
    private Message persist(UUID session, UUID clientId, MessageType type, CodeLanguage language, String content, Jwt jwt) {
        validate(session,clientId,type,language,content);
        // Same PostgreSQL transaction: authorize, lock session row, check retry, assign sequence, insert.
        var s=guard.check(session,jwt,false,true);
        UUID sender=guard.id(jwt);
        Role role=guard.role(jwt);
        var prior=repository.findBySessionIdAndSenderRoleAndSenderIdAndClientMsgId(session,role,sender,clientId);
        if(prior.isPresent()){
            Message m=prior.get();
            if(m.getType()!=type || m.getLanguage()!=language || !Objects.equals(m.getContent(),content))
                throw new ResponseStatusException(HttpStatus.CONFLICT,"Message ID already used with different content.");
            return m;
        }
        if(!s.isActive() || s.isSessionExpired() || Instant.now().isBefore(s.getScheduledStart()))
            throw new ResponseStatusException(HttpStatus.CONFLICT,"The session is not active. Join the video call during its scheduled time.");
        rateLimit(sender,role);
        long sequence=sequences.getNextSequence(session);
        return repository.saveAndFlush(new Message(session,sender,role,clientId,sequence,type,language,content,Instant.now()));
    }
    @Override @Transactional(isolation=Isolation.READ_COMMITTED)
    public Chat send(UUID session,UUID clientId,MessageType type,CodeLanguage language,String content,Jwt jwt) {
        return view(persist(session,clientId,type,language,content,jwt));
    }
    @Override @Transactional(isolation=Isolation.READ_COMMITTED)
    public Message sendMessage(MessageRequestDto request,Jwt jwt) {
        return persist(request.getSessionId(),request.getClientMsgId(),request.getType(),request.getLanguage(),request.getContent(),jwt);
    }
    private static PageRequest page(int limit) {
        if(limit<1||limit>100) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid chat page size.");
        return PageRequest.of(0,limit);
    }
    @Override @Transactional(readOnly=true)
    public List<Chat> history(UUID session,long before,int limit,Jwt jwt) {
        guard.check(session,jwt,false,false);
        if(before<=0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid chat cursor.");
        return repository.findBySessionIdAndSequenceLessThanOrderBySequenceDesc(session,before,page(limit))
            .stream().map(MessageServiceImpl::view).toList();
    }
    @Override @Transactional(readOnly=true)
    public List<Chat> after(UUID session,long after,int limit,Jwt jwt) {
        guard.check(session,jwt,false,false);
        if(after<0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid chat cursor.");
        return repository.findBySessionIdAndSequenceGreaterThanOrderBySequenceAsc(session,after,page(limit))
            .stream().map(MessageServiceImpl::view).toList();
    }
}
