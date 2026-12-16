package com.__on_1_mentor_meet_labmetrix_internships_backend.service;

import java.util.UUID;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.Role;
import com.__on_1_mentor_meet_labmetrix_internships_backend.dto.ServiceViews.Tokens;

/** Internal service only: call after successful credential authentication. */
public interface LoginTokenIssuer {
    Tokens issueForAuthenticatedUser(UUID userId, Role role);
}
