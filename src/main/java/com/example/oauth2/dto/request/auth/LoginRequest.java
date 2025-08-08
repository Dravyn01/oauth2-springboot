package com.example.oauth2.dto.request.auth;

import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest {
    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;
}
