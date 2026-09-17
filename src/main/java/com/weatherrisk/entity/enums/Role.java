package com.weatherrisk.entity.enums;

/**
 * System roles for role-based access control.
 *
 * - USER: Can view airports, aircraft, weather, and run risk evaluations
 * - ADMIN: Full access including managing airports and aircraft profiles
 */
public enum Role {
    USER,
    ADMIN
}
