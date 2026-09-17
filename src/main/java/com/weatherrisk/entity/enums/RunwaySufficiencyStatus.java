package com.weatherrisk.entity.enums;

/**
 * Runway length sufficiency status evaluated against aircraft required runway length.
 *
 * Evaluation Logic (Phase 1 baseline, density altitude adjustment in Phase 3+):
 * - SUFFICIENT: Available runway length ≥ required length + 10% safety margin
 * - INSUFFICIENT: Required runway length > available runway length
 * - NOT_EVALUATED: Runway length check has not been performed (e.g., missing aircraft profile)
 *
 * Stored as VARCHAR in database via @Enumerated(EnumType.STRING).
 */
public enum RunwaySufficiencyStatus {
    /**
     * Runway length provides adequate safety margin (≥ 10% above required).
     */
    SUFFICIENT,

    /**
     * Runway length is less than aircraft's required takeoff/landing distance.
     * Flight should not be attempted on this runway.
     */
    INSUFFICIENT,

    /**
     * Runway sufficiency has not been evaluated for this weather reading and aircraft profile.
     */
    NOT_EVALUATED
}