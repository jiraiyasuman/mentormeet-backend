package com.__on_1_mentor_meet_labmetrix_internships_backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ForgotPasswordRequestDto(@NotBlank @Email @Size(max = 150) String email) {
    @Override public String toString() { return "ForgotPasswordRequestDto[redacted]"; }
}
