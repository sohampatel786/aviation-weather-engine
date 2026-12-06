package com.aviation.core.model;

/**
 * Result of a runway length sufficiency evaluation.
 * Contains the status, explanation, and the adjusted required length
 * (which will incorporate density altitude in future phases).
 */
public class RunwaySufficiencyResult {

    /** Risk assessment: SAFE, CAUTION, or DANGEROUS */
    private RiskStatus status;

    /** Plain-language explanation of the assessment */
    private String reason;

    /**
     * The required runway length after density altitude adjustment.
     * In Phase 1, this equals the input required length.
     * In later phases, this will be increased based on elevation and temperature.
     */
    private double adjustedRequiredLengthFt;

    public RunwaySufficiencyResult() {
    }

    public RunwaySufficiencyResult(RiskStatus status, String reason, double adjustedRequiredLengthFt) {
        this.status = status;
        this.reason = reason;
        this.adjustedRequiredLengthFt = adjustedRequiredLengthFt;
    }

    public RiskStatus getStatus() {
        return status;
    }

    public void setStatus(RiskStatus status) {
        this.status = status;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public double getAdjustedRequiredLengthFt() {
        return adjustedRequiredLengthFt;
    }

    public void setAdjustedRequiredLengthFt(double adjustedRequiredLengthFt) {
        this.adjustedRequiredLengthFt = adjustedRequiredLengthFt;
    }

    @Override
    public String toString() {
        return "RunwaySufficiencyResult{" +
                "status=" + status +
                ", reason='" + reason + '\'' +
                ", adjustedRequiredLengthFt=" + adjustedRequiredLengthFt +
                '}';
    }
}