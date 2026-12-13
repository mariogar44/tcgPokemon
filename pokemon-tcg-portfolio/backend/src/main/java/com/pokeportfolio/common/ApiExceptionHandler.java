package com.pokeportfolio.common;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.converter.HttpMessageNotReadableException;

@RestControllerAdvice
public class ApiExceptionHandler {
  @ExceptionHandler(ResourceNotFoundException.class)
  ResponseEntity<ErrorResponse> notFound(ResourceNotFoundException e) { return ResponseEntity.status(404).body(new ErrorResponse("NOT_FOUND", e.getMessage())); }
  @ExceptionHandler({MethodArgumentNotValidException.class, HttpMessageNotReadableException.class})
  ResponseEntity<ErrorResponse> badRequest() { return ResponseEntity.badRequest().body(new ErrorResponse("VALIDATION_ERROR", "Invalid request")); }
  @ExceptionHandler(DuplicateResourceException.class)
  ResponseEntity<ErrorResponse> conflict(DuplicateResourceException e) { return ResponseEntity.status(409).body(new ErrorResponse("CONFLICT", e.getMessage())); }
  @ExceptionHandler(org.springframework.security.authentication.BadCredentialsException.class)
  ResponseEntity<ErrorResponse> unauthorized() { return ResponseEntity.status(401).body(new ErrorResponse("UNAUTHORIZED", "Invalid credentials")); }
  @ExceptionHandler(org.springframework.security.access.AccessDeniedException.class)
  ResponseEntity<ErrorResponse> forbidden() { return ResponseEntity.status(403).body(new ErrorResponse("FORBIDDEN", "Forbidden")); }
  @ExceptionHandler(ProviderUnavailableException.class)
  ResponseEntity<ErrorResponse> providerUnavailable(ProviderUnavailableException e) { return ResponseEntity.status(503).body(new ErrorResponse("PROVIDER_UNAVAILABLE", e.getMessage())); }
}
