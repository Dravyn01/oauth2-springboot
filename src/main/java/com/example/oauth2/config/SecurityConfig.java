package com.example.oauth2.config;

import com.example.oauth2.config.filter.AuthFilter;
import com.example.oauth2.config.oauth2.CustomOAuth2SuccessHandler;
import com.example.oauth2.config.oauth2.CustomOAuth2UserService;
import com.example.oauth2.config.userDetails.UserDetailsServiceImp;

import lombok.AllArgsConstructor;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration // บอกว่าเป็นคลาส config ของ Spring
@EnableWebSecurity
@AllArgsConstructor
public class SecurityConfig {
    private final UserDetailsServiceImp userDetailsService;
    private final AuthFilter filter;
    private final CustomOAuth2SuccessHandler auth2SuccessHandler;
    private final CustomOAuth2UserService oidcUserService;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        // path สำหรับ public ที่ไม่ต้องการ authentication
        String[] publicEndpoints = {
                "/api/**",
                "/auth/**",
                "/oauth2/**",
                "/login/oauth2/**",
        };

        // path สำหรับ admin (ถ้ามี)
        // String[] adminEndpoints = {
        // "/admin/**",
        // };

        return http
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())

                .authorizeHttpRequests(auth -> {
                    auth.requestMatchers(publicEndpoints).permitAll(); // เข้า path ได้โดยไม่ต้อง authentication
                    // auth.requestMatchers(adminEndpoints).hasRole(UserRole.ADMIN.getAuthority()); เข้าได้เฉพาะ admin
                    auth.anyRequest().authenticated(); // path อื่นๆนอกจากที่กำหนด ต้อง authentication ก่อน
                })

                .oauth2Login(oauth2 -> {
                    oauth2.userInfoEndpoint(userInfo -> userInfo.oidcUserService(oidcUserService));
                    oauth2.successHandler(auth2SuccessHandler);
                })

                .logout(logout -> {
                    logout.logoutSuccessUrl("http://localhost:3000");
                })

                .addFilterBefore(filter, UsernamePasswordAuthenticationFilter.class)
                .authenticationProvider(authenticationProvider()) // ใช้ AuthenticationProvider ที่เราสร้างขึ้น
                .sessionManagement(ssm -> ssm.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // ปิด session แล้วใช้ JWT แทน
                .build();
    }

    // กำหนด provider ที่ต้องการใช้
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(encoder());

        return provider;
    }

    @Bean
    public PasswordEncoder encoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        CorsConfiguration cors = new CorsConfiguration();

        // Allowed Method
        cors.addAllowedMethod("GET");
        cors.addAllowedMethod("POST");
        cors.addAllowedMethod("PUT");
        cors.addAllowedMethod("DELETE");
        cors.addAllowedMethod("OPTIONS");

        cors.addAllowedHeader("*");
        cors.addAllowedOriginPattern("http://localhost:3000");
        cors.setAllowCredentials(true);

        // Cors สำหรับ admin (ถ้ามี)
        // CorsConfiguration corsAdmin = new CorsConfiguration();
        // cors.setAllowCredentials(true);
        // cors.addAllowedMethod(HttpMethod.GET);
        // cors.addAllowedHeader("*");
        // cors.addAllowedOriginPattern("http://localhost:4040");
        // source.registerCorsConfiguration("/admin/**", corsAdmin);

        // กำหนดให้ใช้ cors config นี้ในทุก path
        source.registerCorsConfiguration("/**", cors);
        return source;
    }
}
