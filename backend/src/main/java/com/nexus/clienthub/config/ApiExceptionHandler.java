package com.nexus.clienthub.config;

import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class ApiExceptionHandler {
  @ExceptionHandler(ResponseStatusException.class)
  public ResponseEntity<Map<String, String>> status(ResponseStatusException ex) {
    String reason = ex.getReason() == null ? "Request failed." : ex.getReason();
    return ResponseEntity.status(ex.getStatusCode()).body(Map.of("message", reason));
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ResponseEntity<Map<String, String>> illegal(IllegalArgumentException ex) {
    String reason = ex.getMessage() == null ? "Request failed." : ex.getMessage();
    return ResponseEntity.badRequest().body(Map.of("message", reason));
  }
}
