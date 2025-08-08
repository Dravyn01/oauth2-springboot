package com.example.oauth2.exceptions;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import jakarta.servlet.ServletException;

@ControllerAdvice
public class GlobalExceptionsHandler {
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<?> handleNoResourceFoundException(NoResourceFoundException ex) {
        String noResource = "No static resource /" + ex.getResourcePath();
        return buildError(noResource, HttpStatus.NOT_FOUND);
    }
    
    @ExceptionHandler(DuplicateEmailException.class)
    public ResponseEntity<?> handleDuplicateEmailException(DuplicateEmailException ex) {
        return buildError(ex.getMessage(), HttpStatus.CONFLICT);
    }

    @ExceptionHandler(TokenException.class)
    public ResponseEntity<?> handleTokenException(TokenException ex) {
        return buildError(ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ServletException.class)
    public ResponseEntity<?> handleServletException(ServletException ex) {
        return buildError(ex.getMessage(), HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(LoginFailedException.class)
    public ResponseEntity<?> handleLoginResponse(LoginFailedException ex) {
        return buildError(ex.getMessage(), HttpStatus.BAD_REQUEST);
    }

    public ResponseEntity<?> buildError(String message, HttpStatus status) {
        // BaseResponse<?> body = BaseResponse.error(message, status);

        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", Instant.now());
        body.put("status", status.getReasonPhrase());
        body.put("message", message);
        body.put("code", status.value());

        return ResponseEntity.status(status).body(body);
    }
}
