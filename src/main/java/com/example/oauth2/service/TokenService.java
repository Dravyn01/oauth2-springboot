package com.example.oauth2.service;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.example.oauth2.entity.User;
import com.example.oauth2.utils.JwtUtils;

import lombok.AllArgsConstructor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;

@Service
@AllArgsConstructor
public class TokenService {
    private final JwtUtils jwtUtils;
    private final Logger log = LoggerFactory.getLogger(TokenService.class);

    public ResponseEntity<?> refreshToken(String refreshToken) {
        log.info("Refresh token request received");

        // Validate refresh token
        if (!jwtUtils.isRefreshTokenValid(refreshToken)) {
            log.warn("Invalid refresh token provided");
            return ResponseEntity.status(401).body("Invalid refresh token");
        }

        // Get user from refresh token
        User user = jwtUtils.getUserFromRefreshToken(refreshToken);
        if (user == null) {
            log.warn("User not found for refresh token");
            return ResponseEntity.status(401).body("User not found");
        }

        // Generate new access token
        String newAccessToken = jwtUtils.generateAccessToken(user.getEmail());
        log.info("Generated new access token for user: {}", user.getEmail());

        // Create new access token cookie
        String newAccessTokenCookie = new CookieResponse("access_token", newAccessToken).createCookie();

        return ResponseEntity.status(200)
                .header(HttpHeaders.SET_COOKIE, newAccessTokenCookie)
                .body("Token refreshed successfully");
    }
}
