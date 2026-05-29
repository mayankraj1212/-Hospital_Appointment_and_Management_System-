package com.cts.hams.as.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(AppointmentNotFoundException.class)
	public ResponseEntity<ErrorResponse> handleNotFound(AppointmentNotFoundException ex, HttpServletRequest request) {
		log.error("AppointmentNotFoundException: {} | Path: {}", ex.getMessage(), request.getRequestURI());
		return ResponseEntity.status(HttpStatus.NOT_FOUND)
				.body(buildError(HttpStatus.NOT_FOUND, ex.getMessage(), request.getRequestURI()));
	}

	@ExceptionHandler(SlotUnavailableException.class)
	public ResponseEntity<ErrorResponse> handleSlotUnavailable(SlotUnavailableException ex,
			HttpServletRequest request) {
		log.error("SlotUnavailableException: {} | Path: {}", ex.getMessage(), request.getRequestURI());
		return ResponseEntity.status(HttpStatus.CONFLICT)
				.body(buildError(HttpStatus.CONFLICT, ex.getMessage(), request.getRequestURI()));
	}

	@ExceptionHandler(IllegalStateException.class)
	public ResponseEntity<ErrorResponse> handleIllegalState(IllegalStateException ex, HttpServletRequest request) {
		log.error("IllegalStateException: {} | Path: {}", ex.getMessage(), request.getRequestURI());
		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
				.body(buildError(HttpStatus.BAD_REQUEST, ex.getMessage(), request.getRequestURI()));
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex,
			HttpServletRequest request) {
		log.warn("Validation failed at Path: {}", request.getRequestURI());
		Map<String, Object> errors = new HashMap<>();
		for (FieldError fe : ex.getBindingResult().getFieldErrors()) {
			errors.put(fe.getField(), fe.getDefaultMessage());
			log.warn("  Field '{}' -> {}", fe.getField(), fe.getDefaultMessage());
		}
		errors.put("timestamp", LocalDateTime.now());
		errors.put("status", HttpStatus.BAD_REQUEST.value());
		errors.put("path", request.getRequestURI());
		return ResponseEntity.badRequest().body(errors);
	}

	@ExceptionHandler(AccessDeniedException.class)
	public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException ex, HttpServletRequest request) {
		log.warn("AccessDeniedException at Path: {} | {}", request.getRequestURI(), ex.getMessage());
		return ResponseEntity.status(HttpStatus.FORBIDDEN)
				.body(buildError(HttpStatus.FORBIDDEN, "Access denied: insufficient permissions.", request.getRequestURI()));
	}

	@ExceptionHandler(AuthenticationException.class)
	public ResponseEntity<ErrorResponse> handleAuthentication(AuthenticationException ex, HttpServletRequest request) {
		log.warn("AuthenticationException at Path: {} | {}", request.getRequestURI(), ex.getMessage());
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
				.body(buildError(HttpStatus.UNAUTHORIZED, "Authentication required.", request.getRequestURI()));
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorResponse> handleGeneric(Exception ex, HttpServletRequest request) {
		log.error("Unexpected error at Path: {} | Message: {}", request.getRequestURI(), ex.getMessage(), ex);
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(buildError(HttpStatus.INTERNAL_SERVER_ERROR,
				"An unexpected error occurred. Please try again later.", request.getRequestURI()));
	}

	private ErrorResponse buildError(HttpStatus status, String message, String path) {
		return ErrorResponse.builder().status(status.value()).error(message).path(path).timestamp(LocalDateTime.now())
				.build();
	}
}