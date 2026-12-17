package com.__on_1_mentor_meet_labmetrix_internships_backend.entity;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "mentor_availability",
    schema = "public",
    indexes = @Index(
        name = "idx_mentor_availability_lookup",
        columnList = "mentor_id, start_time, end_time"
    )
)
public class MentorAvailability {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "mentor_id",
        nullable = false,
        updatable = false
    )
    private MentorUser mentor;

    @Column(name = "start_time", nullable = false)
    private Instant startTime;

    @Column(name = "end_time", nullable = false)
    private Instant endTime;

    @Column(
        name = "created_at",
        nullable = false,
        updatable = false
    )
    private Instant createdAt;

    protected MentorAvailability() {
        // Required by JPA.
    }

    public MentorAvailability(
            MentorUser mentor,
            Instant startTime,
            Instant endTime) {

        this.mentor = mentor;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    @PrePersist
    private void initializeCreatedAt() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    public UUID getId() {
        return id;
    }

    public MentorUser getMentor() {
        return mentor;
    }

    public Instant getStartTime() {
        return startTime;
    }

    public Instant getEndTime() {
        return endTime;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}