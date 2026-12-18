package com.__on_1_mentor_meet_labmetrix_internships_backend.service;

public interface StudentPasswordResetService {
    void consume(String token, String newPassword);
}
