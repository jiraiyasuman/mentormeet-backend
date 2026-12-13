package com.__on_1_mentor_meet_labmetrix_internships_backend.dto;

import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

public class MentorRegistrationDto {
 @NotBlank private String username;
 @NotBlank @Size(max=100) private String fullName;
 @NotBlank @Email @Size(max=150) private String email;
 @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) @NotBlank private String password;
 @NotBlank @Size(max=100) private String specialization;
 @NotBlank @Size(max=150) private String qualification;
 @NotNull @PositiveOrZero private Integer yearsOfExperience;
 public MentorRegistrationDto(@NotBlank String username,
		@NotBlank @Size(max = 100) String fullName, @NotBlank @Email @Size(max = 150) String email,
		@NotBlank String password,
		@NotBlank @Size(max = 100) String specialization, @NotBlank @Size(max = 150) String qualification,
		@NotNull @PositiveOrZero Integer yearsOfExperience) {
	super();
	this.username = username;
	this.fullName = fullName;
	this.email = email;
	this.password = password;
	this.specialization = specialization;
	this.qualification = qualification;
	this.yearsOfExperience = yearsOfExperience;
 }
 public MentorRegistrationDto() {
	super();
	// TODO Auto-generated constructor stub
 }
 @Override
 public String toString() { return "MentorRegistrationDto[redacted]"; }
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
 public String getPassword() {
	return password;
 }
 public void setPassword(String password) {
	this.password = password;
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
 
}
