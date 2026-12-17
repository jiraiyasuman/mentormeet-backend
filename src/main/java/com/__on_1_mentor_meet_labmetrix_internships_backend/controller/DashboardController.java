package com.__on_1_mentor_meet_labmetrix_internships_backend.controller;
import java.util.UUID; import org.springframework.web.bind.annotation.*; import org.springframework.security.core.annotation.AuthenticationPrincipal; import org.springframework.security.oauth2.jwt.Jwt; import org.springframework.http.*; import jakarta.validation.Valid; import com.__on_1_mentor_meet_labmetrix_internships_backend.service.DashboardService; import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.DashboardDtos.*; import com.__on_1_mentor_meet_labmetrix_internships_backend.util.CommonUtil;
@RestController @RequestMapping("/api/v1")
public class DashboardController {
 private final DashboardService service; public DashboardController(DashboardService service){this.service=service;}
 @GetMapping({"/mentor/profile","/student/profile"}) public ResponseEntity<?> profile(@AuthenticationPrincipal Jwt jwt){return ok(service.profile(jwt));}
 @GetMapping("/mentor/students") public ResponseEntity<?> students(@AuthenticationPrincipal Jwt jwt){return ok(service.students(jwt));}
 @GetMapping("/student/mentors") public ResponseEntity<?> mentors(@RequestParam(defaultValue="") String query,@AuthenticationPrincipal Jwt jwt){return ok(service.mentors(query,jwt));}
 @GetMapping("/mentor/availability") public ResponseEntity<?> ownAvailability(@AuthenticationPrincipal Jwt jwt){return ok(service.ownAvailability(jwt));}
 @GetMapping("/student/mentors/{mentorId}/availability") public ResponseEntity<?> mentorAvailability(@PathVariable("mentorId") UUID mentorId,@AuthenticationPrincipal Jwt jwt){return ok(service.mentorAvailability(mentorId,jwt));}
 @PostMapping("/mentor/availability") public ResponseEntity<?> availability(@Valid @RequestBody Slot slot,@AuthenticationPrincipal Jwt jwt){return created(service.availability(slot,jwt));}
 @PostMapping("/student/sessions") public ResponseEntity<?> book(@Valid @RequestBody Booking b,@AuthenticationPrincipal Jwt jwt){return created(service.book(b,jwt));}
 @GetMapping({"/mentor/sessions","/student/sessions"}) public ResponseEntity<?> sessions(@RequestParam String status,@AuthenticationPrincipal Jwt jwt){return ok(service.sessions(status,jwt));}
 @PostMapping({"/mentor/feedback","/student/feedback"}) public ResponseEntity<?> feedback(@Valid @RequestBody Feedback f,@AuthenticationPrincipal Jwt jwt){return created(service.feedback(f,jwt));}
 private ResponseEntity<?> ok(Object o){return CommonUtil.createBuildResponse(o,HttpStatus.OK);} private ResponseEntity<?> created(Object o){return CommonUtil.createBuildResponse(o,HttpStatus.CREATED);}
}