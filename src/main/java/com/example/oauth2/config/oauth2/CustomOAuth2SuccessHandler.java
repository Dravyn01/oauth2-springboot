package com.example.oauth2.config.oauth2;

import java.io.IOException;
import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import com.example.oauth2.entity.RefreshToken;
import com.example.oauth2.entity.User;
import com.example.oauth2.repository.UserRepository;
import com.example.oauth2.service.CookieResponse;
import com.example.oauth2.utils.JwtUtils;

import eu.bitwalker.useragentutils.UserAgent;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;

@Component
@AllArgsConstructor
public class CustomOAuth2SuccessHandler implements AuthenticationSuccessHandler {
        private final OAuth2AuthorizedClientService clientService;
        private final UserRepository userRepository;
        private final JwtUtils jwtUtils;
        private final Logger log = LoggerFactory.getLogger(CustomOAuth2SuccessHandler.class);

        @Override
        public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                        Authentication authentication) throws IOException, ServletException {

                OAuth2AuthenticationToken oauthToken = (OAuth2AuthenticationToken) authentication;

                OAuth2AuthorizedClient client = clientService
                                .loadAuthorizedClient(oauthToken.getAuthorizedClientRegistrationId(),
                                                oauthToken.getName());

                // Get User Agent
                UserAgent agent = UserAgent.parseUserAgentString(request.getHeader("User-Agent"));

                String browser = agent.getBrowser().getName();
                String device = agent.getOperatingSystem().getDeviceType().getName();
                String os = agent.getOperatingSystem().getName();

                log.info("Browser: {} Device: {} OS: {}", browser, device, os);

                // ถ้ามี refresh token ให้ save ไปด้วย
                if (client.getRefreshToken() != null) {
                        OidcUser oidcUser = (OidcUser) oauthToken.getPrincipal();

                        // Find User In DB
                        User user = userRepository.findByEmail(oidcUser.getEmail())
                                        .orElseThrow(() -> new RuntimeException("User Not Found"));

                        RefreshToken refresh_token = jwtUtils.saveRefreshToken(
                                        client.getRefreshToken().getTokenValue(),
                                        user.getId(),
                                        agent.getOperatingSystem().getDeviceType().getName(),
                                        client.getClientRegistration().getRegistrationId());

                        String refreshTokenCookie = new CookieResponse("refresh_token", refresh_token.getRefreshToken(),
                                        Duration.ofDays(30), "/api/auth/refresh").createCookie();

                        response.addHeader(HttpHeaders.SET_COOKIE, refreshTokenCookie);
                }

                // redirect ไปหา front-end
                response.sendRedirect("http://localhost:3000");
        }
}
