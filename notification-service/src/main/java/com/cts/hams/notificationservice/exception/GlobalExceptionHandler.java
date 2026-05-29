package com.cts.hams.notificationservice.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

// Catches all exceptions across the app and returns clean JSON error responses
// Eliminates the need for try-catch in every controller method
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    // 404 — notification not found
    @ExceptionHandler(NotificationNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(
            NotificationNotFoundException ex, HttpServletRequest req) {
        log.error("Notification not found: {}", ex.getMessage());
        return new ResponseEntity<>(
                ErrorResponse.builder()
                        .statusCode(HttpStatus.NOT_FOUND.value())
                        .message(ex.getMessage())
                        .timestamp(LocalDateTime.now())
                        .path(req.getRequestURI())
                        .build(),
                HttpStatus.NOT_FOUND);
    }

    // 400 — Bean Validation failed (@Valid on request body)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidation(
            MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(err ->
                errors.put(((FieldError) err).getField(),
                           err.getDefaultMessage()));
        log.error("Validation failed: {}", errors);
        return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
    }

    // 500 — any unexpected error
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneral(
            Exception ex, HttpServletRequest req) {
        log.error("Unexpected error: {}", ex.getMessage());
        return new ResponseEntity<>(
                ErrorResponse.builder()
                        .statusCode(HttpStatus.INTERNAL_SERVER_ERROR.value())
                        .message("Something went wrong: " + ex.getMessage())
                        .timestamp(LocalDateTime.now())
                        .path(req.getRequestURI())
                        .build(),
                HttpStatus.INTERNAL_SERVER_ERROR);
    }
}