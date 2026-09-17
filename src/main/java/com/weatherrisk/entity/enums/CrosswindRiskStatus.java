package com.weatherrisk.entity.enums;

/**
 * Crosswind risk status evaluated against the aircraft's limits.
 *
 * Rules:
 * - SAFE: Crosswind <= 60% of aircraft max limit
 * - CAUTION: Crosswind between 60% and 100% of aircraft limit
 * - DANGEROUS: Crosswind exceeds aircraft limit
 * - UNCERTAIN: Wind direction is variable (VRB), so crosswind is estimated
 */
public enum CrosswindRiskStatus {
    SAFE,
    CAUTION,
    DANGEROUS,
    UNCERTAIN
}
