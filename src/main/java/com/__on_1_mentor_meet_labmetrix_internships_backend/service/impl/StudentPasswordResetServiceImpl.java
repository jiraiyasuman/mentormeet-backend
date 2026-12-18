package com.__on_1_mentor_meet_labmetrix_internships_backend.service.impl;

import org.springframework.stereotype.Service;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.Role;
import com.__on_1_mentor_meet_labmetrix_internships_backend.service.PasswordRecoveryStore;
import com.__on_1_mentor_meet_labmetrix_internships_backend.service.StudentPasswordResetService;

@Service
public class StudentPasswordResetServiceImpl implements StudentPasswordResetService {
    private final PasswordRecoveryStore store;

    public StudentPasswordResetServiceImpl(PasswordRecoveryStore store) {
        this.store = store;
    }

    @Override
    public void consume(String token, String newPassword) {
        store.consume(Role.STUDENT, token, newPassword);
    }
}
