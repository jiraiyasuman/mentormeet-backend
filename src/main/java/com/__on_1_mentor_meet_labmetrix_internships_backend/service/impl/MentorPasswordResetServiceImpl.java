package com.__on_1_mentor_meet_labmetrix_internships_backend.service.impl;

import org.springframework.stereotype.Service;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.Role;
import com.__on_1_mentor_meet_labmetrix_internships_backend.service.PasswordRecoveryStore;
import com.__on_1_mentor_meet_labmetrix_internships_backend.service.MentorPasswordResetService;

@Service
public class MentorPasswordResetServiceImpl implements MentorPasswordResetService {
    private final PasswordRecoveryStore store;

    public MentorPasswordResetServiceImpl(PasswordRecoveryStore store) {
        this.store = store;
    }

    @Override
    public void consume(String token, String newPassword) {
        store.consume(Role.MENTOR, token, newPassword);
    }
}
