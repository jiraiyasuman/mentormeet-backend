package com.__on_1_mentor_meet_labmetrix_internships_backend.dto;
public record LoginTokensDto(String accessToken, String refreshToken, String tokenType) {
    @Override public String toString() { return "LoginTokensDto[redacted]"; }
}
