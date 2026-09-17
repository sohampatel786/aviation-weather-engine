package com.aviation.core.calc;

import com.aviation.core.model.CrosswindResult;
import com.aviation.core.model.MetarData;
import com.aviation.core.model.RiskStatus;

/**
 * Calculates crosswind component for a given runway heading and evaluates
 * risk against an aircraft's maximum demonstrated crosswind limit.
 *
 * Crosswind formula: crosswind = windSpeed * sin(radians(angleDifference))
 * Angle difference is normalized to the 0-180 degree range.
 *
 * For variable wind (VRB), a conservative estimate (windSpeed * 0.7) is used
 * and flagged with "moderate uncertainty" rather than assuming zero crosswind.
 */
public class CrosswindCalculator {

    /**
     * Evaluates crosswind risk for a specific runway and aircraft limit.
     *
     * @param metar the parsed METAR observation data
     * @param runwayHeading runway heading in degrees magnetic (e.g., 90 for RWY 09, 270 for RWY 27)
     * @param maxCrosswindKt aircraft's maximum demonstrated crosswind limit in knots
     * @return CrosswindResult with computed crosswind, status, and reason
     */
    public CrosswindResult calculate(MetarData metar, int runwayHeading, int maxCrosswindKt) {
        if (metar == null) {
            return new CrosswindResult(0.0, null, RiskStatus.SAFE, "No weather data available");
        }

        // Case 1: Calm wind (00000KT)
        if (metar.isCalm() || (metar.getWindSpeedKt() != null && metar.getWindSpeedKt() == 0)) {
            return new CrosswindResult(0.0, null, 0.0, RiskStatus.SAFE, "Wind is calm — zero crosswind component");
        }

        int windSpeed = metar.getWindSpeedKt() != null ? metar.getWindSpeedKt() : 0;
        Integer gustSpeed = metar.getGustSpeedKt();

        // Case 2: Variable wind (VRB)
        if (metar.isVariableWind() || metar.getWindDirection() == null) {
            // Conservative heuristic: assume ~45 degree angle (sin(45°) ≈ 0.707)
            double estimatedCrosswind = windSpeed * 0.7;
            Double estimatedGustCrosswind = gustSpeed != null ? gustSpeed * 0.7 : null;
            // For VRB, assume neutral headwind (cos(45°) ≈ 0.707)
            double estimatedHeadwind = windSpeed * 0.7;

            double effectiveXwind = estimatedGustCrosswind != null
                    ? Math.max(estimatedCrosswind, estimatedGustCrosswind)
                    : estimatedCrosswind;

            RiskStatus status = determineStatus(effectiveXwind, maxCrosswindKt);

            String reason = String.format(
                    "Variable wind direction (%d kt%s) — using conservative crosswind estimate of %.1f kt " +
                    "(moderate uncertainty). Aircraft limit is %d kt.",
                    windSpeed,
                    gustSpeed != null ? " G" + gustSpeed + "kt" : "",
                    effectiveXwind,
                    maxCrosswindKt
            );

            CrosswindResult result = new CrosswindResult(estimatedCrosswind, estimatedGustCrosswind, status, reason, true);
            result.setHeadwindKt(estimatedHeadwind);
            return result;
        }

        // Case 3: Normal directional wind
        int windDirection = metar.getWindDirection();

        // Calculate angular difference normalized to 0-180 degrees
        int angleDiff = Math.abs(windDirection - runwayHeading);
        if (angleDiff > 180) {
            angleDiff = 360 - angleDiff;
        }

        double radians = Math.toRadians(angleDiff);
        double sinAngle = Math.sin(radians);
        double cosAngle = Math.cos(radians);

        double crosswind = windSpeed * sinAngle;
        Double gustCrosswind = gustSpeed != null ? gustSpeed * sinAngle : null;
        double headwind = windSpeed * cosAngle;

        double effectiveCrosswind = gustCrosswind != null
                ? Math.max(crosswind, gustCrosswind)
                : crosswind;

        RiskStatus status = determineStatus(effectiveCrosswind, maxCrosswindKt);

        String reason = buildReason(crosswind, gustCrosswind, status, maxCrosswindKt, runwayHeading, windDirection);

        CrosswindResult result = new CrosswindResult(crosswind, gustCrosswind, status, reason, false);
        result.setHeadwindKt(headwind);
        return result;
    }

    /**
     * Determines risk status based on crosswind value relative to aircraft limit.
     * - SAFE: <= 60% of limit
     * - CAUTION: 60% - 100% of limit
     * - DANGEROUS: > 100% of limit
     */
    private RiskStatus determineStatus(double crosswind, int maxLimit) {
        if (crosswind > maxLimit) {
            return RiskStatus.DANGEROUS;
        } else if (crosswind > maxLimit * 0.6) {
            return RiskStatus.CAUTION;
        } else {
            return RiskStatus.SAFE;
        }
    }

    private String buildReason(double crosswind, Double gustCrosswind, RiskStatus status,
                               int maxLimit, int runwayHeading, int windDirection) {
        StringBuilder sb = new StringBuilder();

        sb.append(String.format("Crosswind is %.1f kt ", crosswind));
        if (gustCrosswind != null) {
            sb.append(String.format("(gusting to %.1f kt) ", gustCrosswind));
        }
        sb.append(String.format("on runway %02d (heading %03d°, wind from %03d°). ",
                (runwayHeading / 10 == 0 ? 36 : runwayHeading / 10), runwayHeading, windDirection));

        double effective = gustCrosswind != null ? Math.max(crosswind, gustCrosswind) : crosswind;

        switch (status) {
            case SAFE:
                sb.append(String.format("Well within aircraft limit of %d kt.", maxLimit));
                break;
            case CAUTION:
                sb.append(String.format("Approaching aircraft limit of %d kt (%.0f%% of limit).",
                        maxLimit, (effective / maxLimit) * 100));
                break;
            case DANGEROUS:
                sb.append(String.format("EXCEEDS aircraft demonstrated crosswind limit of %d kt by %.1f kt.",
                        maxLimit, effective - maxLimit));
                break;
        }

        return sb.toString();
    }
}
