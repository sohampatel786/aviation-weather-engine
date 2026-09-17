package com.aviation.core.calc;

/**
 * Implements core aeronautical physics formulas for flight safety:
 * - Pressure Altitude calculation
 * - ISA Standard Temperature at elevation
 * - Density Altitude calculation
 * - Density Altitude takeoff/landing distance adjustment
 * - Wind effect on takeoff roll (headwind/tailwind)
 * - Aircraft Weight & Payload takeoff distance penalty
 * - Approach crab/drift angle calculation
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

    /**
     * Calculate Pressure Altitude in feet MSL.
     * Formula: PA = Elevation + (29.92 - Altimeter) * 1000
     */
    public static int calculatePressureAltitude(double elevationFt, double altimeterInHg) {
        double pa = elevationFt + (STANDARD_SEA_LEVEL_PRESSURE_INHG - altimeterInHg) * 1000.0;
        return (int) Math.round(pa);
    }

    /**
     * Calculate ISA (International Standard Atmosphere) temperature at elevation in °C.
     * Formula: ISA = 15°C - 1.98°C * (Elevation / 1000)
     */
    public static double calculateISATemperature(double elevationFt) {
        return STANDARD_SEA_LEVEL_TEMP_C - ISA_TEMP_LAPSE_RATE_PER_1000FT * (elevationFt / 1000.0);
    }

    /**
     * Calculate ISA Temperature Deviation in °C (OAT - ISA standard temp).
     * Positive = warmer than standard (worse performance).
     */
    public static double calculateISATemperatureDeviation(double tempC, double elevationFt) {
        double isaTemp = calculateISATemperature(elevationFt);
        return tempC - isaTemp;
    }

    /**
     * Calculate Density Altitude in feet.
     * Formula: DA = PA + 118.8 * (OAT - ISA_Temp)
     */
    public static int calculateDensityAltitude(double elevationFt, double altimeterInHg, double tempC) {
        int pressureAltitude = calculatePressureAltitude(elevationFt, altimeterInHg);
        double isaDeviation = calculateISATemperatureDeviation(tempC, elevationFt);
        double da = pressureAltitude + DENSITY_ALTITUDE_FACTOR * isaDeviation;
        return (int) Math.round(da);
    }

    /**
     * Calculate adjusted required runway length incorporating Density Altitude penalty.
     */
    public static double calculateDensityAltitudeAdjustedLength(double baseRequiredLengthFt, int densityAltitudeFt) {
        if (densityAltitudeFt <= 0) {
            return baseRequiredLengthFt;
        }
        double penaltyFactor = (densityAltitudeFt / 1000.0) * DA_TAKEOFF_PENALTY_PER_1000FT;
        double adjusted = baseRequiredLengthFt * (1.0 + penaltyFactor);
        return Math.ceil(adjusted);
    }

    /**
     * Calculate wind effect on takeoff/landing roll distance:
     * - Headwind reduces required distance by ~1.1% per knot
     * - Tailwind increases required distance by ~5.0% per knot
     */
    public static double calculateWindAdjustedLength(double baseRequiredLengthFt, double headwindComponentKt) {
        if (headwindComponentKt >= 0) {
            // Headwind reduces takeoff roll
            double reductionFactor = 1.0 - (headwindComponentKt * HEADWIND_REDUCTION_PER_KT);
            reductionFactor = Math.max(0.5, reductionFactor);
            return Math.ceil(baseRequiredLengthFt * reductionFactor);
        } else {
            // Tailwind extends takeoff roll
            double tailwindKt = Math.abs(headwindComponentKt);
            double increaseFactor = 1.0 + (tailwindKt * TAILWIND_INCREASE_PER_KT);
            return Math.ceil(baseRequiredLengthFt * increaseFactor);
        }
    }

    /**
     * Calculate Weight & Payload adjustment on required runway length.
     * Higher weight requires higher rotation speed (Vr), extending ground roll.
     *
     * @param baseLengthFt Baseline required length at standard operating weight
     * @param payloadWeightLbs Passengers + cargo weight (lbs)
     * @param fuelWeightLbs Fuel weight (lbs)
     * @param maxTakeoffWeightLbs Aircraft Maximum Takeoff Weight (MTOW in lbs)
     */
    public static double calculateWeightAdjustedLength(
            double baseLengthFt,
            double payloadWeightLbs,
            double fuelWeightLbs,
            double maxTakeoffWeightLbs
    ) {
        if (maxTakeoffWeightLbs <= 0) return baseLengthFt;

        double totalAddedWeight = Math.max(0, payloadWeightLbs + fuelWeightLbs);
        double weightRatio = totalAddedWeight / maxTakeoffWeightLbs;

        // Weight penalty: up to +25% length increase for full payload/fuel load
        double weightPenaltyFactor = 1.0 + (weightRatio * 0.25);

        return Math.ceil(baseLengthFt * weightPenaltyFactor);
    }

    /**
     * Calculate Approach Crab / Drift Angle for crosswind landing.
     * Formula: Crab Angle = arcsin(Crosswind / Vref) in degrees
     */
    public static double calculateCrabAngle(double crosswindKt, double approachSpeedKt) {
        if (approachSpeedKt <= 0) {
            return 0.0;
        }
        double ratio = crosswindKt / approachSpeedKt;
        ratio = Math.max(-1.0, Math.min(1.0, ratio));
        double angleRad = Math.asin(ratio);
        double angleDeg = Math.toDegrees(angleRad);
        return Math.round(angleDeg * 10.0) / 10.0;
    }

    /**
     * Record holding all computed aeronautical physics metrics.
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
        public boolean isHighDensityAltitude() {
            return densityAltitudeFt > 3000;
        }
    }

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
}
