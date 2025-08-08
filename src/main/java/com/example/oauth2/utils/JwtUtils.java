package com.example.oauth2.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.example.oauth2.entity.RefreshToken;
import com.example.oauth2.entity.User;
import com.example.oauth2.repository.TokenRepository;

import javax.crypto.SecretKey;

import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.UUID;

import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;

import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
public class JwtUtils {

    @Value("${jwt.secret_key}")
    private String SECRET_KEY;

    @Value("${jwt.expiration}")
    private long exp;

    @Value("${jwt.refresh_expiration:604800000}")
    private long refreshExp;

    private final TokenRepository tokenRepository;
    private Logger log = LoggerFactory.getLogger(JwtUtils.class);

    // ดึง secret key
    private SecretKey getSecretKey() {
        return Keys.hmacShaKeyFor(SECRET_KEY.getBytes(StandardCharsets.UTF_8));
    }

    // สร้าง access token (JWT)
    public String generateAccessToken(String email) {
        Date now = new Date();
        Date expiration = new Date(now.getTime() + exp);

        return Jwts.builder()
                .subject(email)
                .issuedAt(now)
                .expiration(expiration)
                .signWith(getSecretKey())
                .compact();
    }

    // สร้าง refresh token (UUID)
    public String generateRefreshToken() {
        String refreshToken = UUID.randomUUID().toString();
        log.info("refreshToken: {}", refreshToken);
        return refreshToken;
    }

    public Claims getClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSecretKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String getEmailFromClaims(String token) {
        return getClaims(token).getSubject();
    }

    // ตรวจสอบว่า access token ยังใช้งานได้หรือไม่
    public boolean isAccessTokenValid(String token) {
        try {
            Date expiration = getClaims(token).getExpiration();
            return expiration.after(new Date());
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    // ตรวจสอบว่า refresh token ยังใช้งานได้หรือไม่
    public boolean isRefreshTokenValid(String refreshToken) {
        RefreshToken token = tokenRepository.findByRefreshToken(refreshToken);
        if (token == null) {
            return false;
        }

        return !token.isRevoked() &&
                token.getExpiresAt().isAfter(Instant.now());
    }

    // บันทึก refresh token ลง DB
    public RefreshToken saveRefreshToken(String refreshToken, Long userId, String deviceId, String provider) {
        RefreshToken token = new RefreshToken();
        token.setRefreshToken(refreshToken);
        token.setIssuedAt(Instant.now());
        token.setExpiresAt(Instant.now().plus(Duration.ofDays(7)));
        token.setUser(new User(userId));
        token.setDeviceId(deviceId);
        token.setProvider(provider);
        token.setRevoked(false);

        return tokenRepository.save(token);
    }

    // ยกเลิก refresh token ตาม deviceId
    public void revokeRefreshTokenByDevice(Long userId, String deviceId) {
        List<RefreshToken> tokens = tokenRepository.findAllByUserIdAndDeviceId(userId, deviceId);

        for (RefreshToken token : tokens) {
            token.setRevoked(true);
        }
        tokenRepository.saveAll(tokens);
    }

    // ยกเลิก refresh token ตาม token string
    public void revokeRefreshToken(String refreshToken) {
        RefreshToken token = tokenRepository.findByRefreshToken(refreshToken);
        if (token != null) {
            token.setRevoked(true);
            tokenRepository.save(token);
        }
    }

    // ดึง user จาก refresh token
    public User getUserFromRefreshToken(String refreshToken) {
        RefreshToken token = tokenRepository.findByRefreshToken(refreshToken);
        return token != null ? token.getUser() : null;
    }

    // ยกเลิก refresh token ทั้งหมดของ user
    public void revokeAllRefreshTokensByUser(Long userId) {
        List<RefreshToken> tokens = tokenRepository.findAllByUserId(userId);

        for (RefreshToken token : tokens) {
            token.setRevoked(true);
        }
        tokenRepository.saveAll(tokens);
        log.info("Revoked all refresh tokens for user ID: {}", userId);
    }
}
