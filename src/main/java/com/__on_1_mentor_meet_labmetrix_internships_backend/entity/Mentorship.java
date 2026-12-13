package com.__on_1_mentor_meet_labmetrix_internships_backend.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.MentorshipStatus;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.Role;

@Entity
@Table(
    name = "mentorships",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_student_mentor",
            columnNames = {"student_id", "mentor_id"}
        )
    },
    indexes = {
        @Index(
            name = "idx_mentorship_student",
            columnList = "student_id"
        ),
        @Index(
            name = "idx_mentorship_mentor",
            columnList = "mentor_id"
        ),
        @Index(
            name = "idx_mentorship_mentor_status",
            columnList = "mentor_id,status"
        ),
        @Index(
            name = "idx_mentorship_student_status",
            columnList = "student_id,status"
        )
    }
)
public class Mentorship extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(
        fetch = FetchType.LAZY,
        optional = false
    )
    @JoinColumn(
        name = "student_id",
        nullable = false
    )
    private StudentUser student;

    @ManyToOne(
        fetch = FetchType.LAZY,
        optional = false
    )
    @JoinColumn(
        name = "mentor_id",
        nullable = false
    )
    private MentorUser mentor;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MentorshipStatus status =
            MentorshipStatus.ACTIVE;

    @Transient
    public boolean isActive() {

        return status == MentorshipStatus.ACTIVE;
    }

    @Transient
    public boolean isParticipant(UUID userId, Role role) {

        if (userId == null || role == null) {
            return false;
        }

        if (role == Role.MENTOR) {
            return userId.equals(mentor.getId());
        }

        if (role == Role.STUDENT) {
            return userId.equals(student.getId());
        }

        return false;
    }

	public UUID getId() {
		return id;
	}

	public void setId(UUID id) {
		this.id = id;
	}

	public StudentUser getStudent() {
		return student;
	}

	public void setStudent(StudentUser student) {
		this.student = student;
	}

	public MentorUser getMentor() {
		return mentor;
	}

	public void setMentor(MentorUser mentor) {
		this.mentor = mentor;
	}

	public MentorshipStatus getStatus() {
		return status;
	}

	public void setStatus(MentorshipStatus status) {
		this.status = status;
	}

	public Mentorship(Instant createdAt, Instant updatedAt, String createdBy, String updatedBy, Long version, UUID id,
			StudentUser student, MentorUser mentor, MentorshipStatus status) {
		super(createdAt, updatedAt, createdBy, updatedBy, version);
		this.id = id;
		this.student = student;
		this.mentor = mentor;
		this.status = status;
	}

	public Mentorship() {
		super();
		// TODO Auto-generated constructor stub
	}

	public Mentorship(Instant createdAt, Instant updatedAt, String createdBy, String updatedBy, Long version) {
		super(createdAt, updatedAt, createdBy, updatedBy, version);
		// TODO Auto-generated constructor stub
	}

	@Override
	public String toString() {
		return "Mentorship [id=" + id + ", student=" + student + ", mentor=" + mentor + ", status=" + status + "]";
	}
    
}
