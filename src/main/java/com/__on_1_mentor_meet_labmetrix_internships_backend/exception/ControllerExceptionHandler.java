package com.__on_1_mentor_meet_labmetrix_internships_backend.exception;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.jdbc.BadSqlGrammarException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import com.__on_1_mentor_meet_labmetrix_internships_backend.util.CommonUtil;

@RestControllerAdvice(
        basePackages = "com.__on_1_mentor_meet_labmetrix_internships_backend.controller")
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ControllerExceptionHandler {

    private static final Logger log =
            LoggerFactory.getLogger(ControllerExceptionHandler.class);

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<?> status(ResponseStatusException exception) {
        if (exception.getStatusCode().is5xxServerError()) {
            log.error("Controller request failed: HTTP {}",
                    exception.getStatusCode().value());
        }

        String message = exception.getStatusCode().is5xxServerError()
                ? "Request failed."
                : Objects.toString(exception.getReason(), "Request rejected.");

        return ResponseEntity.status(exception.getStatusCode())
                .body(Map.of("status", "failed", "message", message));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> validation(MethodArgumentNotValidException exception) {
        Map<String, String> errors = new LinkedHashMap<>();

        exception.getBindingResult().getFieldErrors().forEach(error ->
                errors.putIfAbsent(error.getField(),
                        Objects.toString(error.getDefaultMessage(), "Invalid value")));

        return CommonUtil.createErrorResponse(
                errors, "Invalid request.", HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler({
            MethodArgumentTypeMismatchException.class,
            HttpMessageNotReadableException.class
    })
    public ResponseEntity<?> invalid(Exception exception) {
        return CommonUtil.createErrorResponseMessage(
                "Invalid request.", HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(BadSqlGrammarException.class)
    public ResponseEntity<?> databaseSchema(BadSqlGrammarException exception) {
        String state = exception.getSQLException() == null
                ? null : exception.getSQLException().getSQLState();

        // Log the diagnostic SQLSTATE, not request values or credentials.
        log.error("Database query failed; sqlState={}", state);

        // PostgreSQL undefined_table / undefined_column.
        String message = "42P01".equals(state) || "42703".equals(state)
                ? "Database schema is incomplete. Contact the administrator."
                : "Database request failed. Contact the administrator.";

        return CommonUtil.createErrorResponseMessage(
                message, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
