package com.__on_1_mentor_meet_labmetrix_internships_backend.service;
import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.ServiceViews.Profile;
public interface MentorUserService {
    Profile register(MentorRegistrationDto request);
    LoginTokensDto login(UserLoginDto request);
    UsernameAvailabilityDto usernameAvailability(String username);
}
