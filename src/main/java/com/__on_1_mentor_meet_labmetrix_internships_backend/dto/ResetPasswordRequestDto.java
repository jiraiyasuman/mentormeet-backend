package com.__on_1_mentor_meet_labmetrix_internships_backend.dto;

import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

public class ResetPasswordRequestDto {
 @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) @NotBlank @Size(max=512) private String token;
 @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) @NotBlank private String newPassword;
 public String getToken() {
	return token;
 }
 public void setToken(String token) {
	this.token = token;
 }
 public String getNewPassword() {
	return newPassword;
 }
 public void setNewPassword(String newPassword) {
	this.newPassword = newPassword;
 }
 public ResetPasswordRequestDto(@NotBlank @Size(max = 512) String token,
		@NotBlank @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^a-zA-Z0-9\\s])\\S{8,15}$") String newPassword) {
	super();
	this.token = token;
	this.newPassword = newPassword;
 }
 public ResetPasswordRequestDto() {
	super();
	// TODO Auto-generated constructor stub
 }
 @Override
 public String toString() {
	return "ResetPasswordRequestDto [token=" + token + ", newPassword=" + newPassword + "]";
 }

}
