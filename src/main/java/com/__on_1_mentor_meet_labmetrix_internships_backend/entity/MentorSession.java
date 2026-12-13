package com.__on_1_mentor_meet_labmetrix_internships_backend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Positive;

import lombok.*;

import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.Role;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.SessionStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "sessions",
    indexes = {
        @Index(
            name = "idx_session_student",
            columnList = "student_id"
        ),
        @Index(
            name = "idx_session_mentor",
            columnList = "mentor_id"
        ),
        @Index(
            name = "idx_session_status",
            columnList = "status"
        ),
        @Index(
            name = "idx_session_scheduled_start",
            columnList = "scheduled_start"
        )
    }
)
public class MentorSession extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private StudentUser student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "mentor_id", nullable = false)
    private MentorUser mentor;

    @Enumerated(EnumType.STRING)
    @Column(name = "initiated_by", nullable = false)
    private Role initiatedBy;

    @Column(
        name = "room_id",
        nullable = false,
        unique = true,
        updatable = false
    )
    private UUID roomId = UUID.randomUUID();

    @JsonIgnore
    @Column(name = "join_token_hash", length = 64)
    private String joinTokenHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SessionStatus status = SessionStatus.SCHEDULED;

    @Column(name = "scheduled_start", nullable = false)
    private Instant scheduledStart;

    @Positive
    @Column(name = "duration_min", nullable = false)
    private int durationMin;

    @Column(name = "ringing_deadline")
    private Instant ringingDeadline;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "ended_at")
    private Instant endedAt;

    @Column(name = "editor_locked", nullable = false)
    private boolean editorLocked = false;

    @Transient
    public Instant getScheduledEnd() {

        return scheduledStart.plusSeconds(
            durationMin * 60L
        );
    }

    @Transient
    public UUID getInitiatedById() {

        if (initiatedBy == Role.MENTOR) {
            return mentor.getId();
        }

        if (initiatedBy == Role.STUDENT) {
            return student.getId();
        }

        throw new IllegalStateException(
            "Invalid session initiator"
        );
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

    @Transient
    public boolean isActive() {
        return status == SessionStatus.ACTIVE;
    }

    @Transient
    public boolean isSessionExpired() {

        return !Instant.now().isBefore(
            getScheduledEnd()
        );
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

	public Role getInitiatedBy() {
		return initiatedBy;
	}

	public void setInitiatedBy(Role initiatedBy) {
		this.initiatedBy = initiatedBy;
	}

	public UUID getRoomId() {
		return roomId;
	}

	public void setRoomId(UUID roomId) {
		this.roomId = roomId;
	}

	public String getJoinTokenHash() {
		return joinTokenHash;
	}

	public void setJoinTokenHash(String joinTokenHash) {
		this.joinTokenHash = joinTokenHash;
	}

	public SessionStatus getStatus() {
		return status;
	}

	public void setStatus(SessionStatus status) {
		this.status = status;
	}

	public Instant getScheduledStart() {
		return scheduledStart;
	}

	public void setScheduledStart(Instant scheduledStart) {
		this.scheduledStart = scheduledStart;
	}

	public int getDurationMin() {
		return durationMin;
	}

	public void setDurationMin(int durationMin) {
		this.durationMin = durationMin;
	}

	public Instant getRingingDeadline() {
		return ringingDeadline;
	}

	public void setRingingDeadline(Instant ringingDeadline) {
		this.ringingDeadline = ringingDeadline;
	}

	public Instant getStartedAt() {
		return startedAt;
	}

	public void setStartedAt(Instant startedAt) {
		this.startedAt = startedAt;
	}

	public Instant getEndedAt() {
		return endedAt;
	}

	public void setEndedAt(Instant endedAt) {
		this.endedAt = endedAt;
	}

	public boolean isEditorLocked() {
		return editorLocked;
	}

	public void setEditorLocked(boolean editorLocked) {
		this.editorLocked = editorLocked;
	}

	
	public MentorSession(Instant createdAt, Instant updatedAt, String createdBy, String updatedBy, Long version,
			UUID id, StudentUser student, MentorUser mentor, Role initiatedBy, UUID roomId, String joinTokenHash,
			SessionStatus status, Instant scheduledStart, @Positive int durationMin, Instant ringingDeadline,
			Instant startedAt, Instant endedAt, boolean editorLocked, Long version2) {
		super(createdAt, updatedAt, createdBy, updatedBy, version);
		this.id = id;
		this.student = student;
		this.mentor = mentor;
		this.initiatedBy = initiatedBy;
		this.roomId = roomId;
		this.joinTokenHash = joinTokenHash;
		this.status = status;
		this.scheduledStart = scheduledStart;
		this.durationMin = durationMin;
		this.ringingDeadline = ringingDeadline;
		this.startedAt = startedAt;
		this.endedAt = endedAt;
		this.editorLocked = editorLocked;
		version = version2;
	}

	public MentorSession() {
		super();
		// TODO Auto-generated constructor stub
	}

	public MentorSession(Instant createdAt, Instant updatedAt, String createdBy, String updatedBy, Long version) {
		super(createdAt, updatedAt, createdBy, updatedBy, version);
		// TODO Auto-generated constructor stub
	}

	@Override
	public String toString() {
		return "MentorSession [id=" + id + ", student=" + student + ", mentor=" + mentor + ", initiatedBy="
				+ initiatedBy + ", roomId=" + roomId + ", joinTokenHash=" + joinTokenHash + ", status=" + status
				+ ", scheduledStart=" + scheduledStart + ", durationMin=" + durationMin + ", ringingDeadline="
				+ ringingDeadline + ", startedAt=" + startedAt + ", endedAt=" + endedAt + ", editorLocked="
				+ editorLocked + "]";
	}
}