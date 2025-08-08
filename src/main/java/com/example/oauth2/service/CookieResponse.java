package com.example.oauth2.service;

import java.time.Duration;

import org.springframework.http.ResponseCookie;

public class CookieResponse {
    private final String name;
    private final String value;
    private final String path;
    private final Duration maxAge;

    public CookieResponse(String name, String value) {
        this.name = name;
        this.value = value;
        this.maxAge = Duration.ofHours(24); // 24 hours default
        this.path = "/";
    }

    public CookieResponse(String name, String value, Duration maxAge) {
        this.name = name;
        this.value = value;
        this.maxAge = maxAge;
        this.path = "/";
    }

    public CookieResponse(String name, String value, Duration maxAge, String path) {
        this.name = name;
        this.value = value;
        this.maxAge = maxAge;
        this.path = path;
    }

    public String createCookie() {
        ResponseCookie cookie = ResponseCookie.from(name, value != null ? value : "")
                .httpOnly(false)
                .secure(true) // https ถ้าเป็น production
                .path(path)
                .maxAge(maxAge)
                .sameSite("Lax")
                .build();

        /*
         * ถ้าใช้ service นี้ในการ set cookie จะไม่เห็น cookie ใน http
         * จะเห็น cookie ก็ต่อเมื่ออยู่บน https หรือ postman
         */

        return cookie.toString();
    }
}