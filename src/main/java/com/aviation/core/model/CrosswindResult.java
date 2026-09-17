package com.aviation.core.model;

/**
 * Result of a crosswind evaluation for a specific runway and aircraft profile.
 * Contains the computed crosswind component, gust crosswind (if applicable),
 * headwind component, risk status, and a human-readable explanation.
 */
public class CrosswindResult {

    /** Steady crosswind component in knots */
    private double crosswindKt;

    /** Gust crosswind component in knots (null if no gust reported) */
    private Double gustCrosswindKt;

    /** Headwind component in knots (positive = headwind, negative = tailwind) */
    private Double headwindKt;

    /** Risk assessment: SAFE, CAUTION, or DANGEROUS */
    private RiskStatus status;

    /** Plain-language explanation of the assessment */
    private String reason;

    /** True when wind direction is variable (VRB) and crosswind is an estimate */
    private boolean uncertainWind;

    public CrosswindResult() {
    }

    public CrosswindResult(double crosswindKt, Double gustCrosswindKt, RiskStatus status, String reason) {
        this.crosswindKt = crosswindKt;
        this.gustCrosswindKt = gustCrosswindKt;
        this.status = status;
        this.reason = reason;
    }

    public CrosswindResult(double crosswindKt, Double gustCrosswindKt, RiskStatus status, String reason, boolean uncertainWind) {
        this.crosswindKt = crosswindKt;
        this.gustCrosswindKt = gustCrosswindKt;
        this.status = status;
        this.reason = reason;
        this.uncertainWind = uncertainWind;
    }

    public CrosswindResult(double crosswindKt, Double gustCrosswindKt, Double headwindKt, RiskStatus status, String reason) {
        this.crosswindKt = crosswindKt;
        this.gustCrosswindKt = gustCrosswindKt;
        this.headwindKt = headwindKt;
        this.status = status;
        this.reason = reason;
    }

    public double getCrosswindKt() {
        return crosswindKt;
    }

    public void setCrosswindKt(double crosswindKt) {
        this.crosswindKt = crosswindKt;
    }

    public Double getGustCrosswindKt() {
        return gustCrosswindKt;
    }

    public void setGustCrosswindKt(Double gustCrosswindKt) {
        this.gustCrosswindKt = gustCrosswindKt;
    }

    public Double getHeadwindKt() {
        return headwindKt;
    }

    public void setHeadwindKt(Double headwindKt) {
        this.headwindKt = headwindKt;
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

    public boolean isUncertainWind() {
        return uncertainWind;
    }

    public void setUncertainWind(boolean uncertainWind) {
        this.uncertainWind = uncertainWind;
    }

    /** Returns the effective crosswind used for status determination (max of steady and gust) */
    public double getEffectiveCrosswindKt() {
        if (gustCrosswindKt != null) {
            return Math.max(crosswindKt, gustCrosswindKt);
        }
        return crosswindKt;
    }

    @Override
    public String toString() {
        return "CrosswindResult{" +
                "crosswindKt=" + String.format("%.1f", crosswindKt) +
                ", gustCrosswindKt=" + (gustCrosswindKt != null ? String.format("%.1f", gustCrosswindKt) : "none") +
                ", headwindKt=" + (headwindKt != null ? String.format("%.1f", headwindKt) : "none") +
                ", status=" + status +
                ", reason='" + reason + '\'' +
                ", uncertainWind=" + uncertainWind +
                '}';
    }
}