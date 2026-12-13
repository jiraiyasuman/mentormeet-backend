package com.__on_1_mentor_meet_labmetrix_internships_backend.entity;

import jakarta.persistence.*;
import lombok.*;

import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.Role;
import com.fasterxml.jackson.annotation.JsonIgnore;
import org.hibernate.annotations.Check;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "refresh_tokens",
    indexes = {
        @Index(
            name = "idx_refresh_family",
            columnList = "family_id"
        ),
        @Index(
            name = "idx_refresh_mentor",
            columnList = "mentor_id"
        ),
        @Index(
            name = "idx_refresh_student",
            columnList = "student_id"
        ),
        @Index(
            name = "idx_refresh_expiry",
            columnList = "expires_at"
        )
    }
)
@Check(constraints =
    "(mentor_id IS NOT NULL AND student_id IS NULL) OR " +
    "(mentor_id IS NULL AND student_id IS NOT NULL)"
)
public class RefreshToken extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mentor_id")
    private MentorUser mentor;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id")
    private StudentUser student;

    @Column(
        name = "family_id",
        nullable = false,
        updatable = false
    )
    private UUID familyId;

    @JsonIgnore
    @Column(
        name = "token_hash",
        nullable = false,
        unique = true,
        length = 64,
        updatable = false
    )
    private String tokenHash;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "revoked_at")
    private Instant revokedAt;

    @Column(name = "used_at")
    private Instant usedAt;

    @Column(name = "replaced_by_id")
    private UUID replacedById;

    // Check whether the refresh token has expired

    public boolean isExpired() {

        return !expiresAt.isAfter(Instant.now());
    }

    // Check whether the token has been revoked

    public boolean isRevoked() {

        return revokedAt != null;
    }

    // Check whether the token has already been consumed

    public boolean isUsed() {

        return usedAt != null;
    }

    // Check overall token validity

    public boolean isValid() {

        return !isExpired()
                && !isRevoked()
                && !isUsed();
    }

    // Identify the owner role

    @Transient
    public Role getOwnerRole() {

        if (mentor != null && student == null) {

            return Role.MENTOR;
        }

        if (student != null && mentor == null) {

            return Role.STUDENT;
        }

        throw new IllegalStateException(
            "Invalid refresh token owner"
        );
    }

    // Retrieve the owner's UUID

    @Transient
    public UUID getOwnerId() {

        return getOwnerRole() == Role.MENTOR
                ? mentor.getId()
                : student.getId();
    }

	public UUID getId() {
		return id;
	}

	public void setId(UUID id) {
		this.id = id;
	}

	public MentorUser getMentor() {
		return mentor;
	}

	public void setMentor(MentorUser mentor) {
		this.mentor = mentor;
	}

	public StudentUser getStudent() {
		return student;
	}

	public void setStudent(StudentUser student) {
		this.student = student;
	}

	public UUID getFamilyId() {
		return familyId;
	}

	public void setFamilyId(UUID familyId) {
		this.familyId = familyId;
	}

	public String getTokenHash() {
		return tokenHash;
	}

	public void setTokenHash(String tokenHash) {
		this.tokenHash = tokenHash;
	}

	public Instant getExpiresAt() {
		return expiresAt;
	}

	public void setExpiresAt(Instant expiresAt) {
		this.expiresAt = expiresAt;
	}

	public Instant getRevokedAt() {
		return revokedAt;
	}

	public void setRevokedAt(Instant revokedAt) {
		this.revokedAt = revokedAt;
	}

	public Instant getUsedAt() {
		return usedAt;
	}

	public void setUsedAt(Instant usedAt) {
		this.usedAt = usedAt;
	}

	public UUID getReplacedById() {
		return replacedById;
	}

	public void setReplacedById(UUID replacedById) {
		this.replacedById = replacedById;
	}


	public RefreshToken(Instant createdAt, Instant updatedAt, String createdBy, String updatedBy, Long version, UUID id,
			MentorUser mentor, StudentUser student, UUID familyId, String tokenHash, Instant expiresAt,
			Instant revokedAt, Instant usedAt, UUID replacedById, Long version2) {
		super(createdAt, updatedAt, createdBy, updatedBy, version);
		this.id = id;
		this.mentor = mentor;
		this.student = student;
		this.familyId = familyId;
		this.tokenHash = tokenHash;
		this.expiresAt = expiresAt;
		this.revokedAt = revokedAt;
		this.usedAt = usedAt;
		this.replacedById = replacedById;
		version = version2;
	}

	public RefreshToken() {
		super();
		// TODO Auto-generated constructor stub
	}

	public RefreshToken(Instant createdAt, Instant updatedAt, String createdBy, String updatedBy, Long version) {
		super(createdAt, updatedAt, createdBy, updatedBy, version);
		// TODO Auto-generated constructor stub
	}

	@Override
	public String toString() { return "RefreshToken[redacted]"; }
    
}
