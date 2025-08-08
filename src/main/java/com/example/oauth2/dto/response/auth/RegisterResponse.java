package com.example.oauth2.dto.response.auth;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RegisterResponse {
    private long id;
    private String username;
    private String email;
    private String role;
    private boolean is_email_verified;
    private Instant createdAt;
}
