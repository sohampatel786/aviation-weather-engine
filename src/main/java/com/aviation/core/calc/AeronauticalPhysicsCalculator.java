package com.aviation.core.calc;

import com.aviation.core.model.CrosswindResult;
import com.aviation.core.model.RunwaySufficiencyResult;
import com.aviation.core.model.MetarData;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Aeronautical Physics Calculator — Phase 6 Enhancement
 *
 * Implements core aeronautical physics formulas for flight safety:
 * - Pressure Altitude calculation
 * - ISA Standard Temperature at elevation
 * - Density Altitude calculation
 * - Density Altitude takeoff/landing distance adjustment
 * - Wind effect on takeoff roll (headwind/tailwind)
 * - Approach crab/drift angle calculation
 *
 * All calculations follow FAA/ICAO standard atmospheric models.
 */
public class AeronauticalPhysicsCalculator {

    // Standard atmospheric constants
    private static final double STANDARD_SEA_LEVEL_PRESSURE_INHG = 29.92;
    private static final double STANDARD_SEA_LEVEL_TEMP_C = 15.0;
    private static final double ISA_TEMP_LAPSE_RATE_PER_1000FT = 1.98; // °C per 1000 ft
    private static final double DENSITY_ALTITUDE_FACTOR = 118.8; // ft per °C deviation from ISA
    private static final double DA_TAKEOFF_PENALTY_PER_1000FT = 0.10; // 10% per 1000 ft DA
    private static final double HEADWIND_REDUCTION_PER_KT = 0.011; // 1.1% per kt headwind
    private static final double TAILWIND_INCREASE_PER_KT = 0.050; // 5.0% per kt tailwind

    // Approach reference speeds (typical for category calculations)
    private static final double DEFAULT_APPROACH_SPEED_KT = 130.0; // Typical jet approach speed

    /**
     * Calculate Pressure Altitude.
     *
     * Formula: PA = Elevation + (29.92 - Altimeter) * 1000
     *
     * @param elevationFt Airport elevation in feet MSL
     * @param altimeterInHg Current altimeter setting in inches of mercury
     * @return Pressure altitude in feet (rounded to nearest foot)
     */
    public static int calculatePressureAltitude(double elevationFt, double altimeterInHg) {
        double pa = elevationFt + (STANDARD_SEA_LEVEL_PRESSURE_INHG - altimeterInHg) * 1000.0;
        return (int) Math.round(pa);
    }

    /**
     * Calculate ISA (International Standard Atmosphere) temperature at a given elevation.
     *
     * Formula: ISA = 15°C - 1.98°C * (Elevation / 1000)
     *
     * @param elevationFt Airport elevation in feet MSL
     * @return ISA temperature in °C at that elevation
     */
    public static double calculateISATemperature(double elevationFt) {
        return STANDARD_SEA_LEVEL_TEMP_C - ISA_TEMP_LAPSE_RATE_PER_1000FT * (elevationFt / 1000.0);
    }

    /**
     * Calculate ISA Deviation (Temperature deviation from standard).
     *
     * Formula: ISA_Deviation = OAT - ISA_Temp
     *
     * @param tempC Outside air temperature in °C
     * @param elevationFt Airport elevation in feet MSL
     * @return ISA deviation in °C (positive = warmer than standard)
     */
    public static double calculateISATemperatureDeviation(double tempC, double elevationFt) {
        double isaTemp = calculateISATemperature(elevationFt);
        return tempC - isaTemp;
    }

    /**
     * Calculate Density Altitude.
     *
     * Formula: DA = PA + 118.8 * (OAT - ISA_Temp)
     *
     * @param elevationFt Airport elevation in feet MSL
     * @param altimeterInHg Current altimeter setting in inches of mercury
     * @param tempC Outside air temperature in °C
     * @return Density altitude in feet (rounded to nearest foot)
     */
    public static int calculateDensityAltitude(double elevationFt, double altimeterInHg, double tempC) {
        int pressureAltitude = calculatePressureAltitude(elevationFt, altimeterInHg);
        double isaDeviation = calculateISATemperatureDeviation(tempC, elevationFt);
        double da = pressureAltitude + DENSITY_ALTITUDE_FACTOR * isaDeviation;
        return (int) Math.round(da);
    }

    /**
     * Calculate adjusted required runway length incorporating Density Altitude penalty.
     *
     * Formula: Adjusted_Length = Base_Length * (1 + max(0, DA/1000) * 0.10)
     *
     * @param baseRequiredLengthFt Aircraft's baseline required runway length (sea level, standard temp)
     * @param densityAltitudeFt Calculated density altitude in feet
     * @return Adjusted required runway length in feet (rounded up)
     */
    public static double calculateDensityAltitudeAdjustedLength(double baseRequiredLengthFt, int densityAltitudeFt) {
        if (densityAltitudeFt <= 0) {
            return baseRequiredLengthFt;
        }
        double penaltyFactor = (densityAltitudeFt / 1000.0) * DA_TAKEOFF_PENALTY_PER_1000FT;
        double adjusted = baseRequiredLengthFt * (1.0 + penaltyFactor);
        return Math.ceil(adjusted); // Conservative: round up
    }

    /**
     * Calculate wind effect on takeoff/landing roll distance.
     *
     * - Headwind reduces required distance by ~1.1% per knot
     * - Tailwind increases required distance by ~5.0% per knot
     * - Crosswind has no direct effect on roll distance (affects directional control instead)
     *
     * @param baseRequiredLengthFt Baseline required length
     * @param headwindComponentKt Positive for headwind, negative for tailwind, 0 for calm
     * @return Wind-adjusted required length in feet (rounded up)
     */
    public static double calculateWindAdjustedLength(double baseRequiredLengthFt, double headwindComponentKt) {
        if (headwindComponentKt >= 0) {
            // Headwind: reduces required distance
            double reductionFactor = 1.0 - (headwindComponentKt * HEADWIND_REDUCTION_PER_KT);
            // Cap at reasonable minimum (no negative distance)
            reductionFactor = Math.max(0.5, reductionFactor);
            return Math.ceil(baseRequiredLengthFt * reductionFactor);
        } else {
            // Tailwind: increases required distance
            double tailwindKt = Math.abs(headwindComponentKt);
            double increaseFactor = 1.0 + (tailwindKt * TAILWIND_INCREASE_PER_KT);
            return Math.ceil(baseRequiredLengthFt * increaseFactor);
        }
    }

    /**
     * Calculate Approach Crab Angle (Drift Angle) for crosswind landing.
     *
     * Formula: Crab Angle = arcsin(Crosswind / Approach_Speed) in degrees
     *
     * @param crosswindKt Crosswind component in knots
     * @param approachSpeedKt Aircraft approach/reference speed in knots (Vref)
     * @return Crab angle in degrees (rounded to 1 decimal)
     */
    public static double calculateCrabAngle(double crosswindKt, double approachSpeedKt) {
        if (approachSpeedKt <= 0) {
            return 0.0;
        }
        // Clamp ratio to [-1, 1] to avoid NaN from floating point
        double ratio = crosswindKt / approachSpeedKt;
        ratio = Math.max(-1.0, Math.min(1.0, ratio));
        double angleRad = Math.asin(ratio);
        double angleDeg = Math.toDegrees(angleRad);
        return Math.round(angleDeg * 10.0) / 10.0;
    }

    /**
     * Calculate all physics metrics in one call for convenience.
     *
     * @param elevationFt Airport elevation MSL
     * @param altimeterInHg Current altimeter
     * @param tempC Outside air temperature
     * @param baseRequiredLengthFt Aircraft baseline required runway length
     * @param crosswindKt Crosswind component
     * @param headwindKt Headwind component (positive = headwind, negative = tailwind)
     * @param approachSpeedKt Aircraft approach speed (Vref), defaults to 130kt if not provided
     * @return PhysicsMetrics record with all calculated values
     */
    public static PhysicsMetrics calculateAllMetrics(
            double elevationFt,
            double altimeterInHg,
            double tempC,
            double baseRequiredLengthFt,
            double crosswindKt,
            double headwindKt,
            double approachSpeedKt
    ) {
        int pressureAltitude = calculatePressureAltitude(elevationFt, altimeterInHg);
        double isaTemp = calculateISATemperature(elevationFt);
        double isaDeviation = calculateISATemperatureDeviation(tempC, elevationFt);
        int densityAltitude = calculateDensityAltitude(elevationFt, altimeterInHg, tempC);
        double daAdjustedLength = calculateDensityAltitudeAdjustedLength(baseRequiredLengthFt, densityAltitude);
        double windAdjustedLength = calculateWindAdjustedLength(daAdjustedLength, headwindKt);
        double crabAngle = calculateCrabAngle(crosswindKt, approachSpeedKt);

        return new PhysicsMetrics(
                pressureAltitude,
                isaTemp,
                isaDeviation,
                densityAltitude,
                daAdjustedLength,
                windAdjustedLength,
                crabAngle
        );
    }

    /**
     * Immutable record holding all calculated physics metrics.
     */
    public record PhysicsMetrics(
            int pressureAltitudeFt,
            double isaTemperatureC,
            double isaDeviationC,
            int densityAltitudeFt,
            double daAdjustedRequiredLengthFt,
            double windAndDaAdjustedRequiredLengthFt,
            double crabAngleDeg
    ) {
        /**
         * Check if Density Altitude is in "High" regime (DA > 3000 ft).
         */
        public boolean isHighDensityAltitude() {
            return densityAltitudeFt > 3000;
        }

        /**
         * Check if Density Altitude is in "Very High" regime (DA > 6000 ft).
         */
        public boolean isVeryHighDensityAltitude() {
            return densityAltitudeFt > 6000;
        }
    }
}