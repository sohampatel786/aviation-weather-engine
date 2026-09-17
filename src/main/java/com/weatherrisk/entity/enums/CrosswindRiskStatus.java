package com.weatherrisk.entity.enums;

/**
 * Crosswind risk status evaluated against an aircraft's maximum demonstrated crosswind limit.
 *
 * Thresholds (configurable per aircraft profile):
 * - SAFE: Crosswind component ≤ 60% of aircraft's max crosswind limit
 * - CAUTION: Crosswind component > 60% and ≤ 100% of limit
 * - DANGEROUS: Crosswind component > 100% of limit
 * - UNCERTAIN: Wind direction is variable (VRB) — crosswind is a conservative estimate
 *              (0.7 × wind speed). Instructor note: UNCERTAIN is distinct from SAFE/CAUTION/DANGEROUS
 *              as it indicates measurement uncertainty, not a severity level.
 *
 * Stored as VARCHAR in database via @Enumerated(EnumType.STRING).
 */
public enum CrosswindRiskStatus {
    /**
     * Crosswind well within safety margins.
     */
    SAFE,

    /**
     * Crosswind approaching aircraft's demonstrated limit — heightened pilot awareness required.
     */
    CAUTION,

    /**
     * Crosswind exceeds aircraft's maximum demonstrated crosswind component.
     * Flight should not be attempted under these conditions.
     */
    DANGEROUS,

    /**
     * Wind direction is variable (VRB) — crosswind estimate has moderate uncertainty.
     * Conservative 0.7× multiplier applied. Not a severity level; indicates estimation confidence.
     */
    UNCERTAIN
}