package com.__on_1_mentor_meet_labmetrix_internships_backend.repository;

import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.MentorAvailability;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.UUID;

@Repository
public interface MentorAvailabilityRepository
        extends JpaRepository<MentorAvailability, UUID> {

    // Check whether an existing slot overlaps
    // the requested availability period.
    boolean existsByMentor_IdAndStartTimeLessThanAndEndTimeGreaterThan(
            UUID mentorId,
            Instant requestedEnd,
            Instant requestedStart
    );

    // Check whether a requested session falls
    // completely within an existing availability slot.
    boolean existsByMentor_IdAndStartTimeLessThanEqualAndEndTimeGreaterThanEqual(
            UUID mentorId,
            Instant requestedStart,
            Instant requestedEnd
    );

    // Retrieve upcoming availability slots.
    Page<MentorAvailability>
        findAllByMentor_IdAndEndTimeAfterOrderByStartTimeAsc(
            UUID mentorId,
            Instant now,
            Pageable pageable
        );
}