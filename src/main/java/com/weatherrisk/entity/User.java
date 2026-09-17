package com.weatherrisk.entity;

import com.weatherrisk.entity.enums.Role;
import jakarta.persistence.*;
import lombok.*;

/**
 * User entity for authentication and authorization.
 * Represents system users with role-based access control (RBAC).
 *
 * Table: users (avoid reserved SQL keyword "user")
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Unique username for login.
     */
    @Column(name = "username", unique = true, nullable = false, length = 50)
    private String username;

    /**
     * BCrypt-hashed password (Phase 4: Spring Security BCryptPasswordEncoder).
     * Sized for BCrypt hash strings (60 chars) with room for future algorithms.
     */
    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    /**
     * User role for authorization (USER or ADMIN).
     * Stored as VARCHAR via EnumType.STRING for database readability.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 20)
    private Role role;
}
