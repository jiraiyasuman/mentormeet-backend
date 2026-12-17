package com.__on_1_mentor_meet_labmetrix_internships_backend.dto;

import java.time.Instant;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

public record MentorAvailabilityRequestDto(

    @NotNull(message = "Start time is required")
    @Future(message = "Start time must be in the future")
    Instant startTime,

    @NotNull(message = "End time is required")
    Instant endTime

) {

    public DashboardDtos.Slot toSlot() {

        return new DashboardDtos.Slot(
            startTime,
            endTime
        );
    }
}