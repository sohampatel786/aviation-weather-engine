package com.aviation.core.model;

/**
 * Represents the evaluated risk level for flight operations.
 * Used for both crosswind and runway sufficiency assessments.
 */
public enum RiskStatus {
    /**
     * Operation is well within safety margins.
     */
    SAFE,

    /**
     * Operation is approaching safety limits — heightened awareness required.
     */
    CAUTION,

    /**
     * Operation exceeds safety limits — flight should not proceed under these conditions.
     */
    DANGEROUS
}
