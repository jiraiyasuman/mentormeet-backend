import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.DashboardDtos.Meeting;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.service.*;
import java.util.*;
import java.time.*;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;

public class MeetingContractSmoke {
    static void require(boolean ok, String message) { if(!ok) throw new AssertionError(message); }
    static void expect(int status, Runnable action) {
        try { action.run(); throw new AssertionError("Expected HTTP " + status); }
        catch(ResponseStatusException e) { require(e.getStatusCode().value()==status, "HTTP mismatch"); }
    }
    static JsonNode decode(ObjectMapper json, String token, String key, Instant expiry) throws Exception {
        require(token.startsWith("04"),"prefix");
        var bytes=ByteBuffer.wrap(Base64.getDecoder().decode(token.substring(2)));
        require(bytes.getLong()==expiry.getEpochSecond(),"expiry header");
        byte[] iv=new byte[Short.toUnsignedInt(bytes.getShort())]; bytes.get(iv);
        byte[] enc=new byte[Short.toUnsignedInt(bytes.getShort())]; bytes.get(enc);
        require(bytes.get()==1 && !bytes.hasRemaining() && iv.length==12,"GCM wire format");
        Cipher c=Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.DECRYPT_MODE,new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8),"AES"),new GCMParameterSpec(128,iv));
        return json.readTree(c.doFinal(enc));
    }
    public static void main(String[] args) throws Exception {
        ObjectMapper json=new ObjectMapper().findAndRegisterModules();
        var session = new MentorSession();
        session.setId(UUID.randomUUID());
        session.setScheduledStart(Instant.now().minusSeconds(60));
        session.setDurationMin(30);
        var mentor = new MentorUser(); mentor.setId(UUID.randomUUID()); mentor.setFullName("Mentor");
        var student = new StudentUser(); student.setId(UUID.randomUUID()); student.setFullName("Student");
        session.setMentor(mentor); session.setStudent(student);
        SessionGuard guard = new SessionGuard(null,null,null,null) {
            public Role role(Jwt jwt) { return Role.valueOf(jwt.getClaimAsString("role")); }
            public UUID id(Jwt jwt) { return UUID.fromString(jwt.getClaimAsString("userId")); }
            public MentorSession check(UUID id,Jwt jwt,boolean active,boolean lock) {
                if(!session.getId().equals(id))throw new ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND);
                if(!session.isParticipant(id(jwt),role(jwt)))throw SessionGuard.denied();
                return session;
            }
        };
        java.util.function.BiFunction<Role,UUID,Jwt> jwt=(role,id)->Jwt.withTokenValue("mock").header("alg","none").claim("role",role.name()).claim("userId",id.toString()).build();
        Jwt m=jwt.apply(Role.MENTOR,mentor.getId()), s=jwt.apply(Role.STUDENT,student.getId());
        String secret="01234567890123456789012345678901"; // Test credential only.
        MeetingService service=new MeetingService(guard,new ZegoTokenGenerator(json),12345,secret,7200);
        Meeting request=new Meeting(session.getId());
        var mt=service.token(request,m);var st=service.token(request,s);
        require(mt.roomId().equals(st.roomId()),"same room");
        require(!mt.userId().equals(st.userId()),"distinct users");
        require(session.getStatus()==SessionStatus.SCHEDULED, "token must not activate");
        JsonNode claims=decode(json,mt.token(),secret,mt.expiresAt());
        require(claims.path("app_id").asLong()==12345 && claims.path("user_id").asText().equals(mt.userId()),"token identity");
        JsonNode payload=json.readTree(claims.path("payload").asText());
        require(payload.path("room_id").asText().equals(mt.roomId()) && payload.path("privilege").path("1").asInt()==1 && payload.path("privilege").path("2").asInt()==1,"room privilege");
        require(mt.expiresAt().compareTo(session.getScheduledEnd())<=0,"bounded expiry");
        require(json.readTree(json.writeValueAsString(mt)).path("appId").asLong()==12345,"camel-case response");
        expect(403,()->service.token(request,jwt.apply(Role.STUDENT,UUID.randomUUID())));
        expect(404,()->service.token(new Meeting(UUID.randomUUID()),s));
        service.joined(session.getId(),m);
        require(session.getStatus()==SessionStatus.ACTIVE && session.getStartedAt()!=null,"join transition");
        require(service.state(session.getId(),s).get("status").equals("ACTIVE"),"state response");
        session.setScheduledStart(Instant.now().plusSeconds(60));expect(409,()->service.token(request,m));
        session.setScheduledStart(Instant.now().minusSeconds(3600));expect(409,()->service.token(request,s));
        System.out.println("PASS: Token04 GCM round-trip, API casing, same room/distinct identities, authorization, time gates, SDK-join state transition (stub guard).");
    }
}
