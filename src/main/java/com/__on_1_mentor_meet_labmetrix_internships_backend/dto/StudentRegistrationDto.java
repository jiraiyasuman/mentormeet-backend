package com.__on_1_mentor_meet_labmetrix_internships_backend.dto;

import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Getter @Setter  
public class StudentRegistrationDto {
 @NotBlank private String username;
 @NotBlank @Size(max=100) private String fullName;
 @NotBlank @Email @Size(max=150) private String email;
 @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) @NotBlank  private String password;
 @Size(max=150) private String institution;
 @Size(max=100) private String course;
 @Size(max=100) private String specialization;
 @Size(max=500) private String learningGoal;
 @Size(max=500)
 @Pattern(regexp = "^https?://\\S+$", message = "Profile image URL must use HTTP or HTTPS")
 private String profileImageUrl;
 public StudentRegistrationDto(@NotBlank String username,
		@NotBlank @Size(max = 100) String fullName, @NotBlank @Email @Size(max = 150) String email,
		@NotBlank String password,
		@Size(max = 150) String institution, @Size(max = 100) String course, @Size(max = 100) String specialization,
		@Size(max = 500) String learningGoal) {
	super();
	this.username = username;
	this.fullName = fullName;
	this.email = email;
	this.password = password;
	this.institution = institution;
	this.course = course;
	this.specialization = specialization;
	this.learningGoal = learningGoal;
 }
 public StudentRegistrationDto(String username, String fullName, String email,
        String password, String institution, String course, String specialization,
        String learningGoal, String profileImageUrl) {
    this(username, fullName, email, password, institution, course, specialization, learningGoal);
    this.profileImageUrl = profileImageUrl;
 }
 public String getProfileImageUrl() {
    return profileImageUrl;
 }
 public void setProfileImageUrl(String profileImageUrl) {
    this.profileImageUrl = profileImageUrl;
 }
 public StudentRegistrationDto() {
	super();
	// TODO Auto-generated constructor stub
 }
 @Override
 public String toString() { return "StudentRegistrationDto[redacted]"; }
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
}
