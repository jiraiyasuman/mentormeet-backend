package com.__on_1_mentor_meet_labmetrix_internships_backend.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.Role;
import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.UserStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "mentor_user",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_mentor_username",
            columnNames = "username"
        ),
        @UniqueConstraint(
            name = "uk_mentor_email",
            columnNames = "email"
        )
    }
)
public class MentorUser extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotBlank
    @Size(min = 4, max = 30)
    @Pattern(regexp = "^[a-z0-9_]{4,30}$")
    @Column(nullable = false, length = 30)
    private String username;

    @NotBlank
    @Column(nullable = false, length = 100)
    private String fullName;

    @Email
    @NotBlank
    @Column(nullable = false, length = 150)
    private String email;

    @JsonIgnore
    @Column(nullable = false)
    private String password;

    @Column(length = 100)
    private String specialization;

    private String qualification;

    private Integer yearsOfExperience;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserStatus status = UserStatus.ACTIVE;
    @Enumerated(EnumType.STRING)
    private Role role = Role.MENTOR;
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
		return password;
	}
	public void setPasswordHash(String passwordHash) {
		this.password = passwordHash;
	}
	public String getSpecialization() {
		return specialization;
	}
	public void setSpecialization(String specialization) {
		this.specialization = specialization;
	}
	public String getQualification() {
		return qualification;
	}
	public void setQualification(String qualification) {
		this.qualification = qualification;
	}
	public Integer getYearsOfExperience() {
		return yearsOfExperience;
	}
	public void setYearsOfExperience(Integer yearsOfExperience) {
		this.yearsOfExperience = yearsOfExperience;
	}
	public UserStatus getStatus() {
		return status;
	}
	public void setStatus(UserStatus status) {
		this.status = status;
	}
	public Role getRole() {
		return role;
	}
	public void setRole(Role role) {
		this.role = role;
	}
	public MentorUser(Instant createdAt, Instant updatedAt, String createdBy, String updatedBy, Long version, UUID id,
			@NotBlank @Size(min = 4, max = 30) @Pattern(regexp = "^[a-z0-9_]{4,30}$") String username,
			@NotBlank String fullName, @Email @NotBlank String email, String passwordHash, String specialization,
			String qualification, Integer yearsOfExperience, UserStatus status, Role role) {
		super(createdAt, updatedAt, createdBy, updatedBy, version);
		this.id = id;
		this.username = username;
		this.fullName = fullName;
		this.email = email;
		this.password = passwordHash;
		this.specialization = specialization;
		this.qualification = qualification;
		this.yearsOfExperience = yearsOfExperience;
		this.status = status;
		this.role = role;
	}
	public MentorUser() {
		super();
		// TODO Auto-generated constructor stub
	}
	public MentorUser(Instant createdAt, Instant updatedAt, String createdBy, String updatedBy, Long version) {
		super(createdAt, updatedAt, createdBy, updatedBy, version);
		// TODO Auto-generated constructor stub
	}
	@Override
	public String toString() { return "MentorUser[redacted]"; }
}