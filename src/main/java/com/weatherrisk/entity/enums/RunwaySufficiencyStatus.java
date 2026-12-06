package com.weatherrisk.entity.enums;

/**
 * Runway sufficiency status based on aircraft requirements.
 *
 * Rules:
 * - SUFFICIENT: Available runway has >= 10% safety margin over required
 * - INSUFFICIENT: Required runway exceeds available length
 * - NOT_EVALUATED: Evaluation could not be performed
 */
public enum RunwaySufficiencyStatus {
    SUFFICIENT,
    INSUFFICIENT,
    NOT_EVALUATED
}
