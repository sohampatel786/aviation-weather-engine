package com.weatherrisk.entity.enums;

/**
 * User role enumeration for role-based access control (RBAC).
 * Stored as VARCHAR in database via @Enumerated(EnumType.STRING).
 */
public enum Role {
    /**
     * Standard user with read access to weather data and risk evaluations.
     */
    USER,

    /**
     * Administrative user with full access including user management, airport administration,
     * and aircraft profile configuration.
     */
    ADMIN
}