package com.__on_1_mentor_meet_labmetrix_internships_backend.dto;

import lombok.*;
public class AuthenticationResponse {
 private String accessToken;
 private String tokenType;
 private long expiresIn;
 private String role;
 public String getAccessToken() {
	return accessToken;
 }
 public void setAccessToken(String accessToken) {
	this.accessToken = accessToken;
 }
 public String getTokenType() {
	return tokenType;
 }
 public void setTokenType(String tokenType) {
	this.tokenType = tokenType;
 }
 public long getExpiresIn() {
	return expiresIn;
 }
 public void setExpiresIn(long expiresIn) {
	this.expiresIn = expiresIn;
 }
 public String getRole() {
	return role;
 }
 public void setRole(String role) {
	this.role = role;
 }
 public AuthenticationResponse(String accessToken, String tokenType, long expiresIn, String role) {
	super();
	this.accessToken = accessToken;
	this.tokenType = tokenType;
	this.expiresIn = expiresIn;
	this.role = role;
 }
 public AuthenticationResponse() {
	super();
	// TODO Auto-generated constructor stub
 }
 @Override
 public String toString() {
	return "AuthenticationResponse [accessToken=" + accessToken + ", tokenType=" + tokenType + ", expiresIn="
			+ expiresIn + ", role=" + role + "]";
 }
 
}
