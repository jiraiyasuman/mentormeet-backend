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
import lombok.Setter;

@Entity
@Table(name="mentor_password_reset_token")
public class MentorPasswordResetToken extends BaseEntity{
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name="id")
	private int id;
	@Column(name="token",nullable = false,updatable = false)
	private String token;
	@Column(name = "expiry_date_time",nullable = false,updatable = false)
	private LocalDateTime expiryDateTime;
	@OneToOne(
		    fetch = FetchType.LAZY,
		    optional = false
		)
		@JoinColumn(
		    name = "mentor_user",
		    nullable = false,
		    updatable = false
		)
	private MentorUser mentorUser;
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
	public MentorUser getMentorUser() {
		return mentorUser;
	}
	public void setMentorUser(MentorUser mentorUser) {
		this.mentorUser = mentorUser;
	}
	
	@Override
	public String toString() {
		return "MentorPasswordResetToken [id=" + id + ", token=" + token + ", expiryDateTime=" + expiryDateTime
				+ ", mentorUser=" + mentorUser + "]";
	}
	public MentorPasswordResetToken(Instant createdAt, Instant updatedAt, String createdBy, String updatedBy,
			Long version, int id, String token, LocalDateTime expiryDateTime, MentorUser mentorUser) {
		super(createdAt, updatedAt, createdBy, updatedBy, version);
		this.id = id;
		this.token = token;
		this.expiryDateTime = expiryDateTime;
		this.mentorUser = mentorUser;
	}
	public MentorPasswordResetToken() {
		super();
		// TODO Auto-generated constructor stub
	}
	
	
	
}
