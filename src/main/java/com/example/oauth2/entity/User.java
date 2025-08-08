package com.example.oauth2.entity;

import com.example.oauth2.enums.USER_ROLE;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Getter
@Setter
@ToString
@AllArgsConstructor
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(name = "is_email_verified")
    private boolean emailVerified;
    private String password;

    @Enumerated(EnumType.STRING)
    private USER_ROLE role;

    private Instant createdAt;
    private Instant updatedAt;

    public User() {
        this.emailVerified = false; // Default value for email verification
        this.role = USER_ROLE.USER; // Default role
    }

    // Constructor for creating User reference with only ID
    public User(Long id) {
        this.id = id;
    }

    @PrePersist
    private void onCreate() {
        this.createdAt = Instant.now();
    }

    @PreUpdate
    private void onUpdate() {
        this.updatedAt = Instant.now();
    }
}
