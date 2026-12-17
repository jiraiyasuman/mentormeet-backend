package com.__on_1_mentor_meet_labmetrix_internships_backend.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public final class PasswordRecoveryTokens {
    private static final Pattern UUID_TOKEN = Pattern.compile(
        "^[a-f0-9]{8}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{4}-[a-f0-9]{12}$",
        Pattern.CASE_INSENSITIVE);

    private PasswordRecoveryTokens() {}

    public static String generate() {
        // UUID.randomUUID uses a cryptographically strong random generator; 122 random bits.
        return UUID.randomUUID().toString();
    }

    public static String hash(String input) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                .digest(input.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }

    public static String hashToken(String raw) {
        if (raw == null || !UUID_TOKEN.matcher(raw).matches()) {
            throw invalidToken();
        }
        return hash(raw.toLowerCase(Locale.ROOT));
    }

    public static void validatePassword(String password) {
        if (password == null || password.isBlank() || password.length() < 12
                || password.length() > 72
                || password.getBytes(StandardCharsets.UTF_8).length > 72
                || password.indexOf('\0') >= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "Password must contain 12 to 72 characters and at most 72 UTF-8 bytes.");
        }
    }

    public static ResponseStatusException invalidToken() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST,
            "Invalid or expired reset link. Please request a new link.");
    }
}
