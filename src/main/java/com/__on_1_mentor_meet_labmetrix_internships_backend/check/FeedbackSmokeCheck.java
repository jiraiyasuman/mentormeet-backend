package com.__on_1_mentor_meet_labmetrix_internships_backend.check;
import java.time.Instant;
import java.util.*;
import java.lang.reflect.Proxy;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.server.ResponseStatusException;
import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.repository.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.service.SessionGuard;
import com.__on_1_mentor_meet_labmetrix_internships_backend.service.impl.SessionFeedbackServiceImpl;

public class FeedbackSmokeCheck {
 static final UUID ID = UUID.randomUUID(), MENTOR = UUID.randomUUID(), STUDENT = UUID.randomUUID();
 static class Guard extends SessionGuard {
    Role role = Role.MENTOR; boolean deny = false; boolean locked = false;
    final MentorSession session = new MentorSession();
    Guard() {
      super(null,null,null,null);
      MentorUser m = new MentorUser(); m.setId(MENTOR); m.setFullName("Mentor");
      StudentUser s = new StudentUser(); s.setId(STUDENT); s.setFullName("Student");
      session.setMentor(m); session.setStudent(s); session.setId(ID);
      session.setStatus(SessionStatus.ENDED); session.setScheduledStart(Instant.now().minusSeconds(120));
      session.setEndedAt(Instant.now());
    }
    @Override public Role role(Jwt jwt) { return role; }
    @Override public UUID id(Jwt jwt) { return role == Role.MENTOR ? MENTOR : STUDENT; }
    @Override public void account(Jwt jwt) { if(deny) throw denied(); }
    @Override public MentorSession check(UUID id, Jwt jwt, boolean active, boolean lock) {
      account(jwt); if(!ID.equals(id)) throw denied(); locked=lock; return session;
    }
 }
 static void eq(Object a,Object b){if(!Objects.equals(a,b))throw new AssertionError(a+" != "+b);}
 static void expect(int status,Runnable action){
   try{action.run();throw new AssertionError("No exception");}
   catch(ResponseStatusException e){eq(status,e.getStatusCode().value());}
 }
 public static void main(String... args) {
   Guard g = new Guard(); Map<Role,SessionFeedback> store = new EnumMap<>(Role.class);
   SessionFeedbackRepository repo = (SessionFeedbackRepository)Proxy.newProxyInstance(
      SessionFeedbackRepository.class.getClassLoader(),new Class<?>[]{SessionFeedbackRepository.class},(p,m,a)->{
       switch(m.getName()){
         case "existsBySession_IdAndAuthorRole": return store.containsKey((Role)a[1]);
         case "saveAndFlush": SessionFeedback f=(SessionFeedback)a[0]; store.put(f.getAuthorRole(),f); return f;
         case "findAllBySession_IdOrderByCreatedAtAsc": return new ArrayList<>(store.values());
         case "findEligibleSessions":
           eq(g.id(null),a[0]); eq(g.role==Role.MENTOR,a[1]); eq(g.role,a[2]); eq(SessionStatus.ENDED,a[3]); eq(MentorshipStatus.ACTIVE,a[4]);
           return !store.containsKey(g.role) && g.session.getStatus()==SessionStatus.ENDED ? List.of(g.session) : List.of();
         default: throw new UnsupportedOperationException(m.getName());
       }
      });
   var svc = new SessionFeedbackServiceImpl(repo,g);
   var request = new SessionFeedbackRequestDto(ID,5," Helpful ");
   eq(1,svc.eligibleSessions(0,100,null).size());
   var mentorFeedback=svc.submit(request,null);
   eq(Role.MENTOR,mentorFeedback.authorRole()); eq(Role.STUDENT,mentorFeedback.recipientRole()); eq("Helpful",mentorFeedback.comments()); eq(true,g.locked);
   expect(409,()->svc.submit(request,null)); eq(0,svc.eligibleSessions(0,100,null).size());
   g.role=Role.STUDENT; eq(1,svc.eligibleSessions(0,100,null).size());
   eq(Role.MENTOR,svc.submit(request,null).recipientRole()); eq(2,svc.sessionFeedback(ID,null).size());
   expect(400,()->svc.submit(new SessionFeedbackRequestDto(ID,0,"bad"),null));
   expect(400,()->svc.eligibleSessions(0,101,null));
   g.session.setStatus(SessionStatus.ACTIVE); expect(409,()->svc.submit(request,null));
   g.deny=true; expect(403,()->svc.sessionFeedback(ID,null)); expect(403,()->svc.eligibleSessions(0,100,null));
   System.out.println("PASS: both roles, counterpart, duplicate, eligible filtering arguments, ended-only, rating, permission.");
 }
}
