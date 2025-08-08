package com.example.oauth2.dto.request.auth;

import jakarta.persistence.Column;
import lombok.Data;

@Data
public class RegisterRequest {
    @Column(nullable = false)
    private String username;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;
}