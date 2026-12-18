package com.__on_1_mentor_meet_labmetrix_internships_backend.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class ResetPasswordRequestDto {
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @NotBlank
    @Pattern(regexp = "(?i)^[a-f0-9]{8}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{12}$")
    private String token;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @NotBlank
    @Size(min=12,max=72)
    private String newPassword;

    public ResetPasswordRequestDto() {}
    public ResetPasswordRequestDto(String token,String newPassword) {
        this.token=token;
        this.newPassword=newPassword;
    }
    public String getToken() { return token; }
    public void setToken(String token) { this.token=token; }
    public String getNewPassword() { return newPassword; }
    public void setNewPassword(String newPassword) { this.newPassword=newPassword; }
    @Override public String toString() { return "ResetPasswordRequestDto[redacted]"; }
}
