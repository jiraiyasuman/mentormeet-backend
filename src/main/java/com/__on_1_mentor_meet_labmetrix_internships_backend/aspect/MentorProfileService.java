package com.__on_1_mentor_meet_labmetrix_internships_backend.aspect;

import java.util.UUID;

import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.ServiceViews.Profile;

public interface MentorProfileService {
Profile getPublicProfile(UUID id);
}