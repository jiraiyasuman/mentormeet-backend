package com.__on_1_mentor_meet_labmetrix_internships_backend.service.impl;
import java.util.*; import java.time.*; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import org.springframework.jdbc.core.JdbcTemplate; import org.springframework.security.oauth2.jwt.Jwt; import org.springframework.web.server.ResponseStatusException; import org.springframework.http.HttpStatus; import org.springframework.data.domain.PageRequest;
import com.__on_1_mentor_meet_labmetrix_internships_backend.service.*; import com.__on_1_mentor_meet_labmetrix_internships_backend.repository.*; import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.*; import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.*; import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.DashboardDtos.*;
@Service @Transactional
public class DashboardServiceImpl implements DashboardService {
 private final SessionGuard guard; private final JdbcTemplate db; private final MentorSessionRepository sessions; private final MentorUserRepository mentors; private final StudentUserRepository students; private final MentorshipRepository links;
 public DashboardServiceImpl(SessionGuard guard,JdbcTemplate db,MentorSessionRepository sessions,MentorUserRepository mentors,StudentUserRepository students,MentorshipRepository links){this.guard=guard;this.db=db;this.sessions=sessions;this.mentors=mentors;this.students=students;this.links=links;}
 private void role(Jwt jwt,Role role){guard.account(jwt);if(guard.role(jwt)!=role)throw SessionGuard.denied();}
 private ResponseStatusException conflict(String message){return new ResponseStatusException(HttpStatus.CONFLICT,message);}
 private void dates(Instant start,Instant end){long seconds=Duration.between(start,end).getSeconds();if(!start.isAfter(Instant.now())||seconds<60||seconds>7200||!end.equals(start.plusSeconds(seconds))||seconds%60!=0)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Choose a future slot of 1–120 whole minutes");}
 private void requireMentorship(UUID student,UUID mentor){
  if(!links.existsByStudent_IdAndMentor_IdAndStatus(student,mentor,MentorshipStatus.ACTIVE))
   throw new ResponseStatusException(HttpStatus.FORBIDDEN,"The mentor must accept your mentorship request before you can book.");
 }
 private List<AvailabilityView> publishedAvailability(UUID mentor){
  return db.query("select id,start_time,end_time from mentor_availability where mentor_id=? and end_time>now() order by start_time limit 100",
   (rs,n)->new AvailabilityView(rs.getObject("id",UUID.class),rs.getTimestamp("start_time").toInstant(),rs.getTimestamp("end_time").toInstant()),mentor);
 }
 @Transactional(readOnly=true)
 public Object ownAvailability(Jwt jwt){role(jwt,Role.MENTOR);return publishedAvailability(guard.id(jwt));}
 @Transactional(readOnly=true)
 public Object mentorAvailability(UUID mentor,Jwt jwt){
  role(jwt,Role.STUDENT);
  requireMentorship(guard.id(jwt),mentor);
  mentors.findById(mentor).filter(x->x.getStatus()==UserStatus.ACTIVE)
   .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Mentor is no longer available."));
  return publishedAvailability(mentor);
 }
 private void lock(String table,UUID id){db.queryForObject("select id from "+table+" where id=? for update",UUID.class,id);}
 private SessionView view(MentorSession s){return new SessionView(s.getId(),s.getRoomId(),s.getScheduledStart(),s.getScheduledEnd(),s.getStatus().name());}
 public Object profile(Jwt jwt){guard.account(jwt);String table=guard.role(jwt)==Role.MENTOR?"mentor_user":"student_user";return db.queryForMap("select id, username, full_name as \"fullName\", email, specialization from "+table+" where id=?",guard.id(jwt));}
 public Object students(Jwt jwt){role(jwt,Role.MENTOR);return db.queryForList("select s.id,s.username,s.full_name as \"fullName\",s.course from student_user s join mentorships m on m.student_id=s.id where m.mentor_id=? and m.status='ACTIVE' and s.status='ACTIVE' limit 100",guard.id(jwt));}
 public Object mentors(String query,Jwt jwt){role(jwt,Role.STUDENT);if(query.length()>100)throw new ResponseStatusException(HttpStatus.BAD_REQUEST);String q="%"+query+"%";return db.queryForList("select id,full_name as \"fullName\",specialization,years_of_experience as \"yearsOfExperience\" from mentor_user where status='ACTIVE' and (full_name ilike ? or specialization ilike ?) order by full_name limit 100",q,q);}
 public Object availability(Slot slot,Jwt jwt){role(jwt,Role.MENTOR);dates(slot.startTime(),slot.endTime());UUID id=guard.id(jwt);lock("mentor_user",id);if(db.queryForObject("select count(*) from mentor_availability where mentor_id=? and start_time<? and end_time>?",Long.class,id,java.sql.Timestamp.from(slot.endTime()),java.sql.Timestamp.from(slot.startTime()))>0)throw conflict("This availability overlaps a slot you already published.");UUID key=UUID.randomUUID();db.update("insert into mentor_availability(id,mentor_id,start_time,end_time) values(?,?,?,?)",key,id,java.sql.Timestamp.from(slot.startTime()),java.sql.Timestamp.from(slot.endTime()));return Map.of("id",key);}
 public Object book(Booking b,Jwt jwt){role(jwt,Role.STUDENT);dates(b.startTime(),b.endTime());UUID student=guard.id(jwt),mentor=b.mentorId();var m=mentors.findById(mentor).filter(x->x.getStatus()==UserStatus.ACTIVE).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));lock("mentor_user",mentor);lock("student_user",student);requireMentorship(student,mentor);if(db.queryForObject("select count(*) from mentor_availability where mentor_id=? and start_time<=? and end_time>=?",Long.class,mentor,java.sql.Timestamp.from(b.startTime()),java.sql.Timestamp.from(b.endTime()))==0)throw conflict("Choose a time entirely inside the mentor’s published availability.");if(db.queryForObject("select count(*) from sessions where (mentor_id=? or student_id=?) and status in ('SCHEDULED','RINGING','ACTIVE') and scheduled_start<? and scheduled_start+duration_min*interval '1 minute'>?",Long.class,mentor,student,java.sql.Timestamp.from(b.endTime()),java.sql.Timestamp.from(b.startTime()))>0)throw conflict("This time overlaps an existing session for you or the mentor. Choose another time.");var s=new MentorSession();s.setMentor(m);s.setStudent(students.findById(student).orElseThrow());s.setInitiatedBy(Role.STUDENT);s.setScheduledStart(b.startTime());s.setDurationMin((int)Duration.between(b.startTime(),b.endTime()).toMinutes());s.setStatus(SessionStatus.SCHEDULED);
  // This project does not enable JPA auditing; BaseEntity audit columns are NOT NULL.
  Instant now=Instant.now();String actor=student.toString();
  s.setCreatedAt(now);s.setUpdatedAt(now);s.setCreatedBy(actor);s.setUpdatedBy(actor);
  return view(sessions.saveAndFlush(s));}
 public Object sessions(String status,Jwt jwt){guard.account(jwt);if(!Set.of("upcoming","history").contains(status))throw new ResponseStatusException(HttpStatus.BAD_REQUEST);String col=guard.role(jwt)==Role.MENTOR?"mentor_id":"student_id";String condition="upcoming".equals(status)?"status in ('SCHEDULED','RINGING','ACTIVE') and scheduled_start+duration_min*interval '1 minute'>now()":"(status in ('ENDED','DECLINED','MISSED','CANCELLED') or scheduled_start+duration_min*interval '1 minute'<=now())";return db.query("select id,room_id,scheduled_start,scheduled_start+duration_min*interval '1 minute' as finish,status from sessions where "+col+"=? and "+condition+" order by scheduled_start desc limit 100",(rs,n)->new SessionView(rs.getObject("id",UUID.class),rs.getObject("room_id",UUID.class),rs.getTimestamp("scheduled_start").toInstant(),rs.getTimestamp("finish").toInstant(),rs.getString("status")),guard.id(jwt));}
 public Object feedback(Feedback f,Jwt jwt){var s=guard.check(f.sessionId(),jwt,false,true);if(s.getStatus()!=SessionStatus.ENDED)throw conflict("Session must be ended");int inserted=db.update("insert into session_feedback(session_id,author_role,rating,comments) values(?,?,?,?) on conflict do nothing",s.getId(),guard.role(jwt).name(),f.rating(),f.comments());if(inserted==0)throw conflict("Feedback already submitted");return Map.of("sessionId",s.getId());}
}