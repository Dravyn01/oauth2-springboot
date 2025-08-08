package com.example.oauth2.service;

import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.oauth2.dto.BaseResponse;
import com.example.oauth2.dto.request.auth.LoginRequest;
import com.example.oauth2.dto.request.auth.RegisterRequest;
import com.example.oauth2.dto.response.auth.LoginResponse;
import com.example.oauth2.dto.response.auth.RegisterResponse;
import com.example.oauth2.entity.User;
import com.example.oauth2.exceptions.DuplicateEmailException;
import com.example.oauth2.exceptions.LoginFailedException;
import com.example.oauth2.mapper.AuthMapper;
import com.example.oauth2.repository.UserRepository;
import com.example.oauth2.utils.JwtUtils;

import eu.bitwalker.useragentutils.UserAgent;
import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class AuthService {
        private final UserRepository userRepository;
        private final PasswordEncoder passwordEncoder;
        private final AuthenticationManager authenticationManager;
        private final JwtUtils jwtUtils;
        private final AuthMapper authMapper;
        private final GetSubjectFromCookie getSubjectFromCookie;
        private final Logger log = LoggerFactory.getLogger(AuthService.class);

        @Transactional
        public ResponseEntity<BaseResponse<RegisterResponse>> register(RegisterRequest request,
                        HttpServletRequest httpServletRequest) {
                log.info("Register Request: {}", request);

                // เช็คว่าผู้ใช้ login อยู่แล้วหรือไม่
                String accessToken = getSubjectFromCookie.getAccessTokenFromCookie(httpServletRequest);

                if (accessToken != null && jwtUtils.isAccessTokenValid(accessToken)) {
                        String email = jwtUtils.getEmailFromClaims(accessToken);

                        if (email != null && userRepository.existsByEmail(email)) {
                                BaseResponse<RegisterResponse> response = BaseResponse.error(
                                                "คุณเข้าสู่ระบบอยู่แล้ว กรุณาออกจากระบบก่อนสมัครสมาชิกใหม่",
                                                null);
                                return ResponseEntity.status(409).body(response);
                        }
                }

                // If Email Exists
                if (userRepository.existsByEmail(request.getEmail())) {
                        throw new DuplicateEmailException("อีเมลนี้ถูกใช้งานแล้ว");
                }

                // Create a User
                User savedUser = new User();
                savedUser.setUsername(request.getUsername());
                savedUser.setEmail(request.getEmail());
                savedUser.setPassword(passwordEncoder.encode(request.getPassword()));
                savedUser.setEmailVerified(false);

                // Save user
                userRepository.save(savedUser);

                // Build Response
                BaseResponse<RegisterResponse> response = BaseResponse.success(
                                "สมัครสมาชิกสำเร็จ",
                                authMapper.toRegisterResponse(savedUser));

                return ResponseEntity.status(201).body(response);
        }

        public ResponseEntity<BaseResponse<LoginResponse>> login(LoginRequest request,
                        HttpServletRequest httpServletRequest) {
                try {
                        log.info("Login Request: {}", request);

                        // Authenticate user
                        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getEmail(),
                                        request.getPassword()));

                        // Get User-Agent
                        String user_agent = httpServletRequest.getHeader("User-Agent");

                        // Get device
                        String deviceId = UserAgent.parseUserAgentString(user_agent).getOperatingSystem()
                                        .getDeviceType().getName();

                        // Find User In Database
                        User user = userRepository.findByEmail(request.getEmail())
                                        .orElseThrow(() -> new LoginFailedException("ไม่พบผู้ใช้นี้"));

                        // Revoke existing refresh tokens for this device
                        jwtUtils.revokeRefreshTokenByDevice(user.getId(), deviceId);

                        // Generate Access Token(JWT) And RefreshToken (UUID)
                        String accessToken = jwtUtils.generateAccessToken(user.getEmail());
                        String refreshToken = jwtUtils.generateRefreshToken();

                        // Save Refresh Token to Database
                        jwtUtils.saveRefreshToken(refreshToken, user.getId(), deviceId, "local");

                        // Build Access Token Cookie And AccessToken
                        String accessTokenCookie = new CookieResponse("access_token", accessToken, Duration.ofDays(30),
                                        "/api/auth/refresh").createCookie();

                        String refreshTokenCookie = new CookieResponse("refresh_token", refreshToken,
                                        Duration.ofDays(30)).createCookie();

                        log.info("cookies: access={}, refresh={}", accessTokenCookie, refreshTokenCookie);

                        // Build Response
                        BaseResponse<LoginResponse> response = BaseResponse.success("เข้าสู่ระบบสำเร็จ",
                                        authMapper.toLoginResponse(user));

                        return ResponseEntity.ok()
                                        .headers(headers -> {
                                                headers.add(HttpHeaders.SET_COOKIE, accessTokenCookie);
                                                headers.add(HttpHeaders.SET_COOKIE, refreshTokenCookie);
                                        })
                                        .body(response);

                } catch (AuthenticationException e) {
                        log.debug("Exception Login class {}", e.getClass().toString());
                        throw new LoginFailedException("เกิดข้อผิดพลาดไม่สามารถเข้าสู่ระบบได้: " + e.getMessage());
                }
        }

        public ResponseEntity<?> logout() {
                // Clear both cookies
                String accessTokenCookie = new CookieResponse("access_token", null, Duration.ofDays(0)).createCookie();
                String refreshTokenCookie = new CookieResponse("refresh_token", null, Duration.ofDays(0),
                                "/api/auth/refresh")
                                .createCookie();

                return ResponseEntity.status(200)
                                .header(HttpHeaders.SET_COOKIE, accessTokenCookie)
                                .header(HttpHeaders.SET_COOKIE, refreshTokenCookie)
                                .body(BaseResponse.success("ออกจากระบบเรียบร้อย", null));
        }
}
