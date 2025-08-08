package com.example.oauth2.exceptions;

public class LoginFailedException extends RuntimeException {

    public LoginFailedException() {
        super("Login failed. Invalid email or password.");
    }

    public LoginFailedException(String message) {
        super(message);
    }

    public LoginFailedException(String message, Throwable cause) {
        super(message, cause);
    }
} 