package com.example.oauth2.config.filter;

import com.example.oauth2.config.userDetails.UserDetailsServiceImp;
import com.example.oauth2.service.GetSubjectFromCookie;
import com.example.oauth2.utils.JwtUtils;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class AuthFilter extends OncePerRequestFilter {
    private final JwtUtils jwtUtils;
    private final UserDetailsServiceImp userDetailsServiceImp;
    private final Logger log = LoggerFactory.getLogger(AuthFilter.class);
    private final GetSubjectFromCookie getSubjectFromCookie;

    private List<String> EXCLUDED_PATHS = List.of(
            "/auth/login",
            "/auth/register",
            "/auth/refresh"
        );

    @Override
    protected boolean shouldNotFilter(@NonNull HttpServletRequest request) throws ServletException {
        String path = request.getServletPath();
        return EXCLUDED_PATHS.contains(path);
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        // ข้ามการตรวจสอบ token สำหรับ register endpoint
        if (shouldNotFilter(request)) {
            log.info("Skipping token validation for register endpoint");
            filterChain.doFilter(request, response);
            return;
        }

        String accessToken = getSubjectFromCookie.getAccessTokenFromCookie(request);

        log.info("Access token from cookie: {}", accessToken != null ? "present" : "null");

        if (accessToken != null && jwtUtils.isAccessTokenValid(accessToken)) {
            String email = jwtUtils.getEmailFromClaims(accessToken);
            log.info("Valid access token for email: {}", email);

            if (email != null) {
                UserDetails userDetails = userDetailsServiceImp.loadUserByUsername(email);
                log.info("User details loaded: {}", userDetails != null ? userDetails.getUsername() : "null");

                if (userDetails != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
                            userDetails, null, userDetails.getAuthorities());

                    authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authenticationToken);
                    log.info("Authentication set for user: {}", email);
                }
            }
        } else if (accessToken != null) {
            log.warn("Invalid access token provided");
        }

        filterChain.doFilter(request, response);
    }
}
