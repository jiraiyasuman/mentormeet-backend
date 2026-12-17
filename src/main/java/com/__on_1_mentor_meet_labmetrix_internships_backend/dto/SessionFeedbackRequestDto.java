package com.__on_1_mentor_meet_labmetrix_internships_backend.dto;

import java.util.UUID;
import jakarta.validation.constraints.*;

public record SessionFeedbackRequestDto(
    @NotNull(message = "Completed session ID is required") UUID sessionId,
    @NotNull(message = "Rating is required")
    @Min(value = 1, message = "Rating must be at least 1")
    @Max(value = 5, message = "Rating must not exceed 5") Integer rating,
    @NotBlank(message = "Comments are required")
    @Size(max = 1000, message = "Comments must not exceed 1000 characters") String comments
) {}
