package com.__on_1_mentor_meet_labmetrix_internships_backend.entity;

import java.util.UUID;

import jakarta.persistence.*;
import lombok.*;

import org.hibernate.annotations.Check;

import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.CodeLanguage;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.Role;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.RunStatus;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "execution_runs",
    indexes = {
        @Index(
            name = "idx_execution_session",
            columnList = "session_id"
        ),
        @Index(
            name = "idx_execution_mentor",
            columnList = "requested_by_mentor"
        ),
        @Index(
            name = "idx_execution_student",
            columnList = "requested_by_student"
        )
    }
)
@Check(constraints =
    "(requested_by_mentor IS NOT NULL " +
    "AND requested_by_student IS NULL) OR " +
    "(requested_by_mentor IS NULL " +
    "AND requested_by_student IS NOT NULL)"
)
public class ExecutionRun extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "session_id", nullable = false)
    private MentorSession session;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requested_by_mentor")
    private MentorUser requestedByMentor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requested_by_student")
    private StudentUser requestedByStudent;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CodeLanguage language;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RunStatus status = RunStatus.QUEUED;

    @Column(columnDefinition = "text")
    private String output;

    private Integer exitCode;

    private Instant startedAt;

    private Instant finishedAt;

    public Role getRequestedByRole() {

        if (requestedByMentor != null
                && requestedByStudent == null) {

            return Role.MENTOR;
        }

        if (requestedByStudent != null
                && requestedByMentor == null) {

            return Role.STUDENT;
        }

        throw new IllegalStateException(
            "Invalid execution requester"
        );
    }

    public UUID getRequestedById() {

        return getRequestedByRole() == Role.MENTOR
                ? requestedByMentor.getId()
                : requestedByStudent.getId();
    }

	public UUID getId() {
		return id;
	}

	public void setId(UUID id) {
		this.id = id;
	}

	public MentorSession getSession() {
		return session;
	}

	public void setSession(MentorSession session) {
		this.session = session;
	}

	public MentorUser getRequestedByMentor() {
		return requestedByMentor;
	}

	public void setRequestedByMentor(MentorUser requestedByMentor) {
		this.requestedByMentor = requestedByMentor;
	}

	public StudentUser getRequestedByStudent() {
		return requestedByStudent;
	}

	public void setRequestedByStudent(StudentUser requestedByStudent) {
		this.requestedByStudent = requestedByStudent;
	}

	public CodeLanguage getLanguage() {
		return language;
	}

	public void setLanguage(CodeLanguage language) {
		this.language = language;
	}

	public RunStatus getStatus() {
		return status;
	}

	public void setStatus(RunStatus status) {
		this.status = status;
	}

	public String getOutput() {
		return output;
	}

	public void setOutput(String output) {
		this.output = output;
	}

	public Integer getExitCode() {
		return exitCode;
	}

	public void setExitCode(Integer exitCode) {
		this.exitCode = exitCode;
	}

	public Instant getStartedAt() {
		return startedAt;
	}

	public void setStartedAt(Instant startedAt) {
		this.startedAt = startedAt;
	}

	public Instant getFinishedAt() {
		return finishedAt;
	}

	public void setFinishedAt(Instant finishedAt) {
		this.finishedAt = finishedAt;
	}

	public ExecutionRun(Instant createdAt, Instant updatedAt, String createdBy, String updatedBy, Long version, UUID id,
			MentorSession session, MentorUser requestedByMentor, StudentUser requestedByStudent, CodeLanguage language,
			RunStatus status, String output, Integer exitCode, Instant startedAt, Instant finishedAt) {
		super(createdAt, updatedAt, createdBy, updatedBy, version);
		this.id = id;
		this.session = session;
		this.requestedByMentor = requestedByMentor;
		this.requestedByStudent = requestedByStudent;
		this.language = language;
		this.status = status;
		this.output = output;
		this.exitCode = exitCode;
		this.startedAt = startedAt;
		this.finishedAt = finishedAt;
	}

	public ExecutionRun() {
		super();
		// TODO Auto-generated constructor stub
	}

	public ExecutionRun(Instant createdAt, Instant updatedAt, String createdBy, String updatedBy, Long version) {
		super(createdAt, updatedAt, createdBy, updatedBy, version);
		// TODO Auto-generated constructor stub
	}

	@Override
	public String toString() {
		return "ExecutionRun [id=" + id + ", session=" + session + ", requestedByMentor=" + requestedByMentor
				+ ", requestedByStudent=" + requestedByStudent + ", language=" + language + ", status=" + status
				+ ", output=" + output + ", exitCode=" + exitCode + ", startedAt=" + startedAt + ", finishedAt="
				+ finishedAt + "]";
	}
    
}