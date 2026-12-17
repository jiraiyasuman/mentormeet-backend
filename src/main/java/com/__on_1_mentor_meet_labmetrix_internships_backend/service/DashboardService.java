package com.__on_1_mentor_meet_labmetrix_internships_backend.service;
import java.util.*; import java.time.*; import org.springframework.security.oauth2.jwt.Jwt; import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.DashboardDtos.*;
public interface DashboardService {
 Object profile(Jwt jwt); Object students(Jwt jwt); Object mentors(String query,Jwt jwt); Object availability(Slot slot,Jwt jwt); Object ownAvailability(Jwt jwt); Object mentorAvailability(UUID mentorId,Jwt jwt); Object book(Booking booking,Jwt jwt); Object sessions(String status,Jwt jwt); Object feedback(Feedback feedback,Jwt jwt);
}