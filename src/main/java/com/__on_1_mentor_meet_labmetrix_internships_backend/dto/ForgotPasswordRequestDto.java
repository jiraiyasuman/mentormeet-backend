package com.__on_1_mentor_meet_labmetrix_internships_backend.dto;

import java.util.UUID;
import jakarta.validation.constraints.*;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.*;
public record ForgotPasswordRequestDto(@NotBlank @Email @Size(max=150) String email) {}
