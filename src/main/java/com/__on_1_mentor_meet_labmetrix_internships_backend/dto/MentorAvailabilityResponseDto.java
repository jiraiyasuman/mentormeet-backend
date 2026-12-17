package com.__on_1_mentor_meet_labmetrix_internships_backend.dto;

import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.MentorAvailability;

import java.time.Instant;
import java.util.UUID;

public record MentorAvailabilityResponseDto(

    UUID id,
    Instant startTime,
    Instant endTime

) {

    public static MentorAvailabilityResponseDto from(
            MentorAvailability availability) {

        return new MentorAvailabilityResponseDto(
            availability.getId(),
            availability.getStartTime(),
            availability.getEndTime()
        );
    }
}