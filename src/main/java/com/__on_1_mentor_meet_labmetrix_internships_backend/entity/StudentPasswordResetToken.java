package com.__on_1_mentor_meet_labmetrix_internships_backend.entity;

import java.time.Instant;
import java.time.LocalDateTime;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
@Entity
@Table(name="student_password_reset_token")
public class StudentPasswordResetToken extends BaseEntity{

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name="id")
	private int id;
	@Column(name="token",nullable = false,updatable = false)
	private String token;
	@Column(name = "expiry_date_time",nullable = false,updatable = false)
	private LocalDateTime expiryDateTime;
	@OneToOne(fetch = FetchType.LAZY)
	@JoinColumn(
	    name = "student_user",
	    nullable = false,
	    unique = true
	)
	private StudentUser studentUser;
	
	public StudentPasswordResetToken(Instant createdAt, Instant updatedAt, String createdBy, String updatedBy,
			Long version) {
		super(createdAt, updatedAt, createdBy, updatedBy, version);
		// TODO Auto-generated constructor stub
	}
	public StudentPasswordResetToken(Instant createdAt, Instant updatedAt, String createdBy, String updatedBy,
			Long version, int id, String token, LocalDateTime expiryDateTime, StudentUser studentUser) {
		super(createdAt, updatedAt, createdBy, updatedBy, version);
		this.id = id;
		this.token = token;
		this.expiryDateTime = expiryDateTime;
		this.studentUser = studentUser;
	}
	public int getId() {
		return id;
	}
	public void setId(int id) {
		this.id = id;
	}
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	public LocalDateTime getExpiryDateTime() {
		return expiryDateTime;
	}
	public void setExpiryDateTime(LocalDateTime expiryDateTime) {
		this.expiryDateTime = expiryDateTime;
	}
	public StudentUser getStudentUser() {
		return studentUser;
	}
	public void setStudentUser(StudentUser studentUser) {
		this.studentUser = studentUser;
	}
	public StudentPasswordResetToken() {
		super();
		// TODO Auto-generated constructor stub
	}
	@Override
	public String toString() {
		return "StudentPasswordResetToken [id=" + id + ", token=" + token + ", expiryDateTime=" + expiryDateTime
				+ ", studentUser=" + studentUser + "]";
	}
	
}
