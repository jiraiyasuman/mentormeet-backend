package com.__on_1_mentor_meet_labmetrix_internships_backend.util;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.constant.Role;
import com.__on_1_mentor_meet_labmetrix_internships_backend.handler.GenericResponse;

import jakarta.servlet.http.HttpServletRequest;

public final class CommonUtil {

    private static final String SUCCESS = "success";
    private static final String FAILED = "failed";

    private CommonUtil() {
        // Prevent utility class instantiation
    }

    // Success response with data

    public static ResponseEntity<?> createBuildResponse(
            Object data,
            HttpStatus status) {

        GenericResponse response = GenericResponse.builder()
                .responseStatus(status)
                .status(SUCCESS)
                .message(SUCCESS)
                .data(data)
                .build();

        return response.create();
    }

    // Success response with custom message

    public static ResponseEntity<?> createBuildResponseMessage(
            String message,
            HttpStatus status) {

        GenericResponse response = GenericResponse.builder()
                .responseStatus(status)
                .status(SUCCESS)
                .message(message)
                .build();

        return response.create();
    }

    // Success response with data and custom message

    public static ResponseEntity<?> createBuildResponse(
            Object data,
            String message,
            HttpStatus status) {

        GenericResponse response = GenericResponse.builder()
                .responseStatus(status)
                .status(SUCCESS)
                .message(message)
                .data(data)
                .build();

        return response.create();
    }

    // Error response with data

    public static ResponseEntity<?> createErrorResponse(
            Object data,
            HttpStatus status) {

        GenericResponse response = GenericResponse.builder()
                .responseStatus(status)
                .status(FAILED)
                .message(FAILED)
                .data(data)
                .build();

        return response.create();
    }

    // Error response with custom message

    public static ResponseEntity<?> createErrorResponseMessage(
            String message,
            HttpStatus status) {

        GenericResponse response = GenericResponse.builder()
                .responseStatus(status)
                .status(FAILED)
                .message(message)
                .build();

        return response.create();
    }

    // Error response with data and custom message

    public static ResponseEntity<?> createErrorResponse(
            Object data,
            String message,
            HttpStatus status) {

        GenericResponse response = GenericResponse.builder()
                .responseStatus(status)
                .status(FAILED)
                .message(message)
                .data(data)
                .build();

        return response.create();
    }

    // Retrieve application base URL

    public static String getUrl(HttpServletRequest request) {

        return ServletUriComponentsBuilder
                .fromContextPath(request)
                .build()
                .toUriString();
    }

    // Retrieve authenticated JWT

    public static Jwt getLoggedInJwt() {

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "User is not authenticated"
            );
        }

        if (authentication.getPrincipal() instanceof Jwt jwt) {

            return jwt;
        }

        throw new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Invalid authentication principal"
        );
    }

    // Retrieve authenticated user ID

    public static UUID getLoggedInUserId() {

        String userId = getLoggedInJwt()
                .getClaimAsString("userId");

        if (userId == null || userId.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "User ID is missing from JWT"
            );
        }

        try {

            return UUID.fromString(userId);

        } catch (IllegalArgumentException ex) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid user ID"
            );
        }
    }

    // Retrieve authenticated username

    public static String getLoggedInUsername() {

        String username = getLoggedInJwt()
                .getClaimAsString("username");

        if (username == null || username.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Username is missing from JWT"
            );
        }

        return username;
    }

    // Retrieve authenticated user role

    public static Role getLoggedInUserRole() {

        String role = getLoggedInJwt()
                .getClaimAsString("role");

        if (role == null || role.isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "User role is missing from JWT"
            );
        }

        try {

            return Role.valueOf(role);

        } catch (IllegalArgumentException ex) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid user role"
            );
        }
    }

    // Check whether logged-in user is a mentor

    public static boolean isMentor() {

        return getLoggedInUserRole() == Role.MENTOR;
    }

    // Check whether logged-in user is a student

    public static boolean isStudent() {

        return getLoggedInUserRole() == Role.STUDENT;
    }

    // Validate required role

    public static void validateRole(Role requiredRole) {

        if (getLoggedInUserRole() != requiredRole) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Access denied"
            );
        }
    }

    // Retrieve authenticated mentor ID

    public static UUID getLoggedInMentorId() {

        validateRole(Role.MENTOR);

        return getLoggedInUserId();
    }

    // Retrieve authenticated student ID

    public static UUID getLoggedInStudentId() {

        validateRole(Role.STUDENT);

        return getLoggedInUserId();
    }

    // Retrieve JWT unique identifier

    public static String getJwtId() {

        return getLoggedInJwt().getId();
    }
}