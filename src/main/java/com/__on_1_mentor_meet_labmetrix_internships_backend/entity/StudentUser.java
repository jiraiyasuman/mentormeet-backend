package com.__on_1_mentor_meet_labmetrix_internships_backend.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.UserStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;

import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "student_user",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_student_username",
            columnNames = "username"
        ),
        @UniqueConstraint(
            name = "uk_student_email",
            columnNames = "email"
        )
    }
)
public class StudentUser extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotBlank
    @Size(min = 4, max = 30)
    @Pattern(regexp = "^[a-z0-9_]{4,30}$")
    @Column(nullable = false, length = 30)
    private String username;

    @NotBlank
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String fullName;

    @NotBlank
    @Email
    @Column(nullable = false, length = 150)
    private String email;

    @JsonIgnore
    @Column(nullable = false)
    private String passwordHash;

    @Column(length = 150)
    private String institution;

    @Column(length = 100)
    private String course;

    @Column(length = 100)
    private String specialization;

    @Column(length = 500)
    private String learningGoal;

    @Column(length = 500)
    private String profileImageUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private UserStatus status = UserStatus.ACTIVE;

	public UUID getId() {
		return id;
	}

	public void setId(UUID id) {
		this.id = id;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getFullName() {
		return fullName;
	}

	public void setFullName(String fullName) {
		this.fullName = fullName;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPasswordHash() {
		return passwordHash;
	}

	public void setPasswordHash(String passwordHash) {
		this.passwordHash = passwordHash;
	}

	public String getInstitution() {
		return institution;
	}

	public void setInstitution(String institution) {
		this.institution = institution;
	}

	public String getCourse() {
		return course;
	}

	public void setCourse(String course) {
		this.course = course;
	}

	public String getSpecialization() {
		return specialization;
	}

	public void setSpecialization(String specialization) {
		this.specialization = specialization;
	}

	public String getLearningGoal() {
		return learningGoal;
	}

	public void setLearningGoal(String learningGoal) {
		this.learningGoal = learningGoal;
	}

	public String getProfileImageUrl() {
		return profileImageUrl;
	}

	public void setProfileImageUrl(String profileImageUrl) {
		this.profileImageUrl = profileImageUrl;
	}

	public UserStatus getStatus() {
		return status;
	}

	public void setStatus(UserStatus status) {
		this.status = status;
	}

	public StudentUser() {
		super();
		// TODO Auto-generated constructor stub
	}

	public StudentUser(Instant createdAt, Instant updatedAt, String createdBy, String updatedBy, Long version) {
		super(createdAt, updatedAt, createdBy, updatedBy, version);
		// TODO Auto-generated constructor stub
	}

	@Override
	public String toString() { return "StudentUser[redacted]"; }

	public StudentUser(Instant createdAt, Instant updatedAt, String createdBy, String updatedBy, Long version, UUID id,
			@NotBlank @Size(min = 4, max = 30) @Pattern(regexp = "^[a-z0-9_]{4,30}$") String username,
			@NotBlank @Size(max = 100) String fullName, @NotBlank @Email String email, String passwordHash,
			String institution, String course, String specialization, String learningGoal, String profileImageUrl,
			UserStatus status) {
		super(createdAt, updatedAt, createdBy, updatedBy, version);
		this.id = id;
		this.username = username;
		this.fullName = fullName;
		this.email = email;
		this.passwordHash = passwordHash;
		this.institution = institution;
		this.course = course;
		this.specialization = specialization;
		this.learningGoal = learningGoal;
		this.profileImageUrl = profileImageUrl;
		this.status = status;
	}
    
    
}