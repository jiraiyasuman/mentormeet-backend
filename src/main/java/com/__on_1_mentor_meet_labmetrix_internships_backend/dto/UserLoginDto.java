package com.__on_1_mentor_meet_labmetrix_internships_backend.dto;

import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
public class UserLoginDto {
 @NotBlank @Email @Size(max=150) private String email;
 @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) @NotBlank @Size(max=128) private String password;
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
 public UserLoginDto(@NotBlank @Email @Size(max = 150) String email, @NotBlank @Size(max = 128) String password) {
	super();
	this.email = email;
	this.password = password;
 }
 public UserLoginDto() {
	super();
	// TODO Auto-generated constructor stub
 }
 @Override
 public String toString() { return "UserLoginDto[redacted]"; }
 
}
