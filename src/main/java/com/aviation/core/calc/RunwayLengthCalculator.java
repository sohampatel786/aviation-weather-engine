package com.aviation.core.calc;

import com.aviation.core.model.RiskStatus;
import com.aviation.core.model.RunwaySufficiencyResult;

/**
 * Evaluates whether a runway's available length is sufficient for an aircraft's
 * takeoff and landing requirements.
 *
 * Supports both standard direct comparison (Phase 1) and full aeronautical physics
 * adjustments including density altitude and wind components (Phase 6).
 */
public class RunwayLengthCalculator {

    /**
     * Standard runway sufficiency evaluation (Phase 1).
     * Compares required vs actual runway length directly with a percentage safety margin.
     *
     * @param requiredLengthFt aircraft baseline required runway length in feet (sea level, standard temp)
     * @param actualLengthFt available runway length in feet
     * @param elevationFt airport elevation in feet above mean sea level (MSL)
     * @param tempC outside air temperature in degrees Celsius
     * @return RunwaySufficiencyResult with status, explanation, and adjusted required length
     */
    public RunwaySufficiencyResult calculate(double requiredLengthFt, double actualLengthFt,
                                             double elevationFt, double tempC) {
        if (actualLengthFt <= 0 || requiredLengthFt <= 0) {
            return new RunwaySufficiencyResult(
                    RiskStatus.DANGEROUS,
                    "Invalid runway dimensions provided",
                    requiredLengthFt
            );
        }

        double adjustedRequiredLengthFt = requiredLengthFt;

        // Calculate safety margin percentage: (actual - required) / required
        double marginPercent = ((actualLengthFt - adjustedRequiredLengthFt) / adjustedRequiredLengthFt) * 100.0;

        RiskStatus status;
        String reason;

        if (adjustedRequiredLengthFt > actualLengthFt) {
            status = RiskStatus.DANGEROUS;
            double deficit = adjustedRequiredLengthFt - actualLengthFt;
            reason = String.format(
                    "INSUFFICIENT RUNWAY: Required %.0f ft exceeds available %.0f ft by %.0f ft. " +
                    "Cannot safely operate on this runway.",
                    adjustedRequiredLengthFt, actualLengthFt, deficit
            );
        } else if (marginPercent < 10.0) {
            status = RiskStatus.CAUTION;
            reason = String.format(
                    "MARGINAL RUNWAY: Available %.0f ft provides only %.1f%% safety margin " +
                    "over required %.0f ft (recommended minimum margin is 10%%).",
                    actualLengthFt, marginPercent, adjustedRequiredLengthFt
            );
        } else {
            status = RiskStatus.SAFE;
            reason = String.format(
                    "Runway length is SUFFICIENT: Available %.0f ft provides %.1f%% safety margin " +
                    "over required %.0f ft.",
                    actualLengthFt, marginPercent, adjustedRequiredLengthFt
            );
        }

        return new RunwaySufficiencyResult(status, reason, adjustedRequiredLengthFt);
    }

    /**
     * Advanced aeronautical physics runway sufficiency calculation (Phase 6).
     * Incorporates Density Altitude performance penalty and headwind/tailwind roll effects.
     *
     * @param requiredLengthFt Aircraft baseline required length
     * @param actualLengthFt Airport available runway length
     * @param elevationFt Airport elevation MSL
     * @param tempC Ambient temperature in °C
     * @param altimeterInHg Altimeter in inches of mercury (defaults to 29.92 if <= 0)
     * @param headwindKt Headwind component in knots (positive = headwind, negative = tailwind)
     * @return RunwaySufficiencyResult with physics-adjusted required length and detailed rationale
     */
    public RunwaySufficiencyResult calculateWithPhysics(
            double requiredLengthFt,
            double actualLengthFt,
            double elevationFt,
            double tempC,
            double altimeterInHg,
            double headwindKt
    ) {
        if (actualLengthFt <= 0 || requiredLengthFt <= 0) {
            return new RunwaySufficiencyResult(
                    RiskStatus.DANGEROUS,
                    "Invalid runway dimensions provided",
                    requiredLengthFt
            );
        }

        double alt = altimeterInHg > 0 ? altimeterInHg : 29.92;
        int densityAltitude = AeronauticalPhysicsCalculator.calculateDensityAltitude(elevationFt, alt, tempC);
        double daAdjusted = AeronauticalPhysicsCalculator.calculateDensityAltitudeAdjustedLength(requiredLengthFt, densityAltitude);
        double finalAdjustedRequired = AeronauticalPhysicsCalculator.calculateWindAdjustedLength(daAdjusted, headwindKt);

        double marginPercent = ((actualLengthFt - finalAdjustedRequired) / finalAdjustedRequired) * 100.0;

        RiskStatus status;
        String reason;

        if (finalAdjustedRequired > actualLengthFt) {
            status = RiskStatus.DANGEROUS;
            double deficit = finalAdjustedRequired - actualLengthFt;
            reason = String.format(
                    "INSUFFICIENT RUNWAY (High DA/Wind): Adjusted required %.0f ft (base %.0f ft, DA %d ft) " +
                    "exceeds available %.0f ft by %.0f ft.",
                    finalAdjustedRequired, requiredLengthFt, densityAltitude, actualLengthFt, deficit
            );
        } else if (marginPercent < 10.0) {
            status = RiskStatus.CAUTION;
            reason = String.format(
                    "MARGINAL RUNWAY: Available %.0f ft provides only %.1f%% safety margin " +
                    "over adjusted required %.0f ft (DA %d ft, %s%.0f kt wind).",
                    actualLengthFt, marginPercent, finalAdjustedRequired, densityAltitude,
                    headwindKt >= 0 ? "headwind " : "tailwind ", Math.abs(headwindKt)
            );
        } else {
            status = RiskStatus.SAFE;
            reason = String.format(
                    "Runway length is SUFFICIENT: Available %.0f ft provides %.1f%% safety margin " +
                    "over adjusted required %.0f ft (DA %d ft).",
                    actualLengthFt, marginPercent, finalAdjustedRequired, densityAltitude
            );
        }

        return new RunwaySufficiencyResult(status, reason, finalAdjustedRequired);
    }
}
