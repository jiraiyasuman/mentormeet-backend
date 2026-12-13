package com.__on_1_mentor_meet_labmetrix_internships_backend.exception;
import org.springframework.core.annotation.Order;
import org.springframework.core.Ordered;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;
import java.util.Map;
@RestControllerAdvice(basePackages="com.__on_1_mentor_meet_labmetrix_internships_backend.controller")
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ControllerExceptionHandler {
 @ExceptionHandler(ResponseStatusException.class)
 public ResponseEntity<?> status(ResponseStatusException e) {
  return ResponseEntity.status(e.getStatusCode()).body(Map.of("status","failed","message", e.getStatusCode().is5xxServerError()?"Request failed":java.util.Objects.toString(e.getReason(), "Request rejected")));
 }
 @ExceptionHandler({MethodArgumentNotValidException.class, MethodArgumentTypeMismatchException.class, org.springframework.http.converter.HttpMessageNotReadableException.class})
 public ResponseEntity<?> invalid(Exception e) { return ResponseEntity.badRequest().body(Map.of("status","failed","message","Invalid request")); }
}
