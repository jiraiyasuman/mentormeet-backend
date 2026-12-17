package com.__on_1_mentor_meet_labmetrix_internships_backend.dto;

import jakarta.validation.constraints.*;

/** before and after are mutually exclusive; MessageController validates that rule. */
public record MessageHistoryRequestDto(
        @Positive Long before,
        @PositiveOrZero Long after,
        @Min(1) @Max(100) Integer limit) {}
