package com.aviation.core.model;

/**
 * Overall risk level for flight operations.
 * Applied to both crosswind and runway sufficiency checks.
 */
public enum RiskStatus {
    SAFE,       // Well within operating limits
    CAUTION,    // Close to operating limits — pilot discretion needed
    DANGEROUS   // Exceeds operating limits — do not operate
}
