package com.__on_1_mentor_meet_labmetrix_internships_backend.dto;

import jakarta.validation.constraints.*;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

public class UserDTO {
 @NotBlank private String name;
 @NotBlank @Email private String email;
 @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) @NotBlank private String password;
 public String getName() {
	return name;
 }
 public void setName(String name) {
	this.name = name;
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
 public UserDTO(@NotBlank String name, @NotBlank @Email String email, @NotBlank String password) {
	super();
	this.name = name;
	this.email = email;
	this.password = password;
 }
 public UserDTO() {
	super();
	// TODO Auto-generated constructor stub
 }
 @Override
 public String toString() {
	return "UserDTO [name=" + name + ", email=" + email + ", password=" + password + "]";
 }
 
}
