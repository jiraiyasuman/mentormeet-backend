package com.__on_1_mentor_meet_labmetrix_internships_backend.verification;
import java.lang.reflect.*;
import java.time.Instant;
import java.util.*;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.repository.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.service.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.service.impl.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.controller.MessageController;

public class MessageServiceSmoke {
    static final UUID SID=UUID.randomUUID(), MID=UUID.randomUUID(), STUDENT=UUID.randomUUID();
    static final List<Message> messages=new ArrayList<>();
    static final MentorSession booked=new MentorSession();
    static void check(boolean ok,String label){if(!ok)throw new AssertionError(label);}
    static Jwt jwt(UUID id,Role role){return Jwt.withTokenValue("mock").header("alg","HS256").claim("userId",id.toString()).claim("role",role.name()).build();}
    static void expect(int status,Runnable action){
        try{action.run();throw new AssertionError("Expected HTTP "+status);}
        catch(ResponseStatusException ex){check(ex.getStatusCode().value()==status,"HTTP "+ex.getStatusCode());}
    }
    static class Guard extends SessionGuard {
        boolean locked=false;
        Guard(){super(null,null,null,null);}
        @Override public MentorSession check(UUID id,Jwt jwt,boolean active,boolean lock){
            if(!id.equals(SID)||!(id(jwt).equals(MID)&&role(jwt)==Role.MENTOR||id(jwt).equals(STUDENT)&&role(jwt)==Role.STUDENT))throw denied();
            locked=lock;return booked;
        }
    }
    static class Redis extends StringRedisTemplate{
        long count=1;
        @Override @SuppressWarnings("unchecked")
        public <T> T execute(RedisScript<T> script,List<String> keys,Object... args){return (T)Long.valueOf(count);}
    }
    static MessageRepository repository(Guard guard){
        return (MessageRepository)Proxy.newProxyInstance(MessageServiceSmoke.class.getClassLoader(),new Class[]{MessageRepository.class},(p,m,a)->{
            switch(m.getName()){
                case "findBySessionIdAndSenderRoleAndSenderIdAndClientMsgId":
                    check(guard.locked,"retry lookup must follow lock");
                    return messages.stream().filter(x->x.getSessionId().equals(a[0])&&x.getSenderRole()==a[1]&&x.getSenderId().equals(a[2])&&x.getClientMsgId().equals(a[3])).findFirst();
                case "lastSequence":
                    check(guard.locked,"sequence requires session lock");
                    return messages.stream().mapToLong(Message::getSequence).max().orElse(0);
                case "saveAndFlush":
                    check(guard.locked,"persist requires session lock");
                    Message msg=(Message)a[0];Field field=Message.class.getDeclaredField("id");field.setAccessible(true);field.set(msg,UUID.randomUUID().toString());
                    messages.add(msg);return msg;
                case "findBySessionIdAndSequenceLessThanOrderBySequenceDesc":
                    return messages.stream().filter(x->x.getSequence()<(Long)a[1]).sorted(Comparator.comparingLong(Message::getSequence).reversed()).limit(((Pageable)a[2]).getPageSize()).toList();
                case "findBySessionIdAndSequenceGreaterThanOrderBySequenceAsc":
                    return messages.stream().filter(x->x.getSequence()>(Long)a[1]).sorted(Comparator.comparingLong(Message::getSequence)).limit(((Pageable)a[2]).getPageSize()).toList();
                default: throw new UnsupportedOperationException(m.getName());
            }
        });
    }
    public static void main(String... args){
        booked.setScheduledStart(Instant.now().minusSeconds(120));booked.setDurationMin(30);booked.setStatus(SessionStatus.ACTIVE);
        Guard guard=new Guard();Redis redis=new Redis();
        MessageRepository repo=repository(guard);
        MessageServiceImpl service=new MessageServiceImpl(repo,guard,redis,new MessageSequenceService(repo));
        Jwt mentor=jwt(MID,Role.MENTOR),student=jwt(STUDENT,Role.STUDENT),stranger=jwt(UUID.randomUUID(),Role.STUDENT);
        UUID client=UUID.randomUUID();
        var m=service.send(SID,client,MessageType.TEXT,null,"Hello",mentor);
        check(m.sequence()==1&&m.senderId().equals(MID)&&m.senderRole()==Role.MENTOR,"first send");
        var retry=service.send(SID,client,MessageType.TEXT,null,"Hello",mentor);
        check(retry.id().equals(m.id())&&messages.size()==1,"idempotent retry");
        expect(409,()->service.send(SID,client,MessageType.TEXT,null,"changed",mentor));
        var second=service.sendMessage(new MessageRequestDto(SID,client,MessageType.CODE,CodeLanguage.JAVA,"int x=1;"),student);
        check(second.getSequence()==2&&second.getSenderId().equals(STUDENT),"independent sender and sequence");
        check(service.after(SID,0,50,student).size()==2,"student receives both messages");
        check(service.history(SID,3,1,mentor).get(0).sequence()==2,"history newest first");
        check(service.history(SID,2,10,mentor).get(0).sequence()==1,"older cursor");
        check(service.after(SID,1,10,mentor).get(0).sequence()==2,"forward cursor");
        expect(403,()->service.history(SID,99,10,stranger));
        expect(403,()->service.send(SID,UUID.randomUUID(),MessageType.TEXT,null,"x",stranger));
        expect(400,()->service.send(SID,UUID.randomUUID(),MessageType.TEXT,CodeLanguage.JAVA,"x",mentor));
        expect(400,()->service.send(SID,UUID.randomUUID(),MessageType.SYSTEM,null,"x",mentor));
        expect(400,()->service.send(SID,UUID.randomUUID(),MessageType.TEXT,null,"😀".repeat(5001),mentor));
        redis.count=61;expect(429,()->service.send(SID,UUID.randomUUID(),MessageType.TEXT,null,"x",mentor));
        booked.setStatus(SessionStatus.ENDED);
        expect(409,()->service.send(SID,UUID.randomUUID(),MessageType.TEXT,null,"x",mentor));
        check(service.history(SID,99,10,student).size()==2,"history after session end");
        check(service.send(SID,client,MessageType.TEXT,null,"Hello",mentor).id().equals(m.id()),"late exact retry");
        MessageController controller=new MessageController(service);
        expect(400,()->controller.history(SID,1L,0L,10,mentor));
        check(controller.history(SID,null,0L,10,mentor).getHeaders().getCacheControl().equals("no-store"),"no-store");
        check(!m.toString().contains("Hello"),"redacted DTO");
        System.out.println("PASS: authorization, per-session lock ordering, sequence, retry, sender, active-only send, history, cursor paging, validation, rate limit, no-store (mock repository/Redis; not a database test).");
    }
}
