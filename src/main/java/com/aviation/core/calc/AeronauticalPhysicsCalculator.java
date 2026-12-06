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
     * Calculate True Airspeed (TAS) in knots from Calibrated Airspeed (CAS) / Indicated Airspeed (IAS),
     * cruise altitude in feet, and Outside Air Temperature (OAT in °C).
     *
     * Aviation rule of thumb & density ratio calculation:
     * Density Altitude DA = PA + 118.8 * (OAT - ISA)
     * TAS = CAS * (1 + 0.02 * (DA / 1000))
     */
    public static double calculateTrueAirspeed(double casKt, double altitudeFt, double oatC) {
        if (casKt <= 0) return 0.0;
        int da = calculateDensityAltitude(altitudeFt, STANDARD_SEA_LEVEL_PRESSURE_INHG, oatC);
        double daFactor = 1.0 + (0.02 * (da / 1000.0));
        daFactor = Math.max(0.8, daFactor);
        double tas = casKt * daFactor;
        return Math.round(tas * 10.0) / 10.0;
    }

    /**
     * Calculate Freezing Level ($0°C$ Isotherm Altitude) in feet MSL.
     * Formula: Freezing Level = Surface Elevation + (Surface OAT / 1.98°C) * 1000 ft
     * If OAT <= 0, freezing level is at or near the surface.
     */
    public static int calculateFreezingLevel(double elevationFt, double surfaceTempC) {
        if (surfaceTempC <= 0) {
            return (int) Math.round(Math.max(0, elevationFt));
        }
        double freezingAlt = elevationFt + (surfaceTempC / ISA_TEMP_LAPSE_RATE_PER_1000FT) * 1000.0;
        return (int) Math.round(freezingAlt);
    }

    /**
     * Leg navigation calculation result incorporating True Track, Winds Aloft vector,
     * Drift/Crab angle, True Heading, Groundspeed, and Estimated Time Enroute (ETE).
     */
    public record LegNavigationResult(
            double distanceNm,
            int trueTrackDeg,
            double tasKt,
            double headwindComponentKt,
            double crosswindComponentKt,
            double driftAngleDeg,
            int trueHeadingDeg,
            double groundspeedKt,
            double eteMinutes
    ) {}

    /**
     * Calculates leg navigation parameters with winds aloft.
     *
     * @param distanceNm Great circle distance in Nautical Miles
     * @param trueTrackDeg True flight path track (000° - 359°)
     * @param tasKt True Airspeed in knots
     * @param windDirDeg Wind direction in degrees (where wind is blowing FROM)
     * @param windSpeedKt Wind speed in knots
     */
    public static LegNavigationResult calculateLegNavigation(
            double distanceNm,
            int trueTrackDeg,
            double tasKt,
            int windDirDeg,
            int windSpeedKt
    ) {
        if (tasKt <= 0) {
            tasKt = 420.0; // Default standard jet cruise
        }

        // Relative wind angle = Wind Direction - True Track
        double relativeAngleRad = Math.toRadians((windDirDeg - trueTrackDeg + 360) % 360);

        // Headwind is positive when blowing against track (cos(relative angle))
        // Tailwind is negative headwind
        double headwindKt = windSpeedKt * Math.cos(relativeAngleRad);
        double crosswindKt = windSpeedKt * Math.sin(relativeAngleRad);

        // Wind Correction Angle (WCA) / Drift Angle: sin(WCA) = Crosswind / TAS
        double ratio = crosswindKt / tasKt;
        ratio = Math.max(-1.0, Math.min(1.0, ratio));
        double driftAngleDeg = Math.toDegrees(Math.asin(ratio));

        // True Heading = True Track + Drift Angle (modulo 360)
        double th = (trueTrackDeg + driftAngleDeg + 360.0) % 360.0;
        int trueHeading = (int) Math.round(th);

        // Groundspeed = TAS * cos(WCA) - Headwind
        double gs = (tasKt * Math.cos(Math.toRadians(driftAngleDeg))) - headwindKt;
        gs = Math.max(30.0, gs); // minimum positive groundspeed clamp

        // ETE in minutes = (Distance / GS) * 60
        double eteMin = (distanceNm / gs) * 60.0;

        return new LegNavigationResult(
                Math.round(distanceNm * 10.0) / 10.0,
                trueTrackDeg,
                Math.round(tasKt * 10.0) / 10.0,
                Math.round(headwindKt * 10.0) / 10.0,
                Math.round(crosswindKt * 10.0) / 10.0,
                Math.round(driftAngleDeg * 10.0) / 10.0,
                trueHeading,
                Math.round(gs * 10.0) / 10.0,
                Math.round(eteMin * 10.0) / 10.0
        );
    }

    /**
     * Trip Fuel Calculation Result according to FAA / ICAO Annex 6 standards.
     */
    public record FuelCalculationResult(
            double taxiFuelKg,
            double climbFuelPenaltyKg,
            double tripCruiseFuelKg,
            double contingencyFuelKg,
            double alternateReserveFuelKg,
            double totalRampFuelRequiredKg,
            double fuelEnduranceHours
    ) {}

    /**
     * Calculates trip fuel breakdown and required ramp fuel according to FAA/ICAO standards.
     *
     * @param totalFlightTimeHours Total ETE across all flight legs in hours
     * @param fuelFlowKgPerHour Aircraft cruise fuel flow rate (kg/hr)
     * @param numberOfClimbs Number of takeoffs/climbs in the route
     * @param isJet True if turbine/jet aircraft, false for light piston GA
     */
    public static FuelCalculationResult calculateFuelPlan(
            double totalFlightTimeHours,
            double fuelFlowKgPerHour,
            int numberOfClimbs,
            boolean isJet
    ) {
        if (fuelFlowKgPerHour <= 0) {
            fuelFlowKgPerHour = isJet ? 2400.0 : 35.0;
        }

        // 1. Taxi & APU fuel
        double taxiFuelKg = isJet ? 200.0 : 12.0;

        // 2. Climb fuel penalty: each climb burns extra ~35% fuel over cruise for 15-20 min climb
        double climbFuelPenaltyKg = numberOfClimbs * (fuelFlowKgPerHour * 0.25);

        // 3. Trip cruise fuel = Flight Time * Fuel Flow
        double tripCruiseFuelKg = totalFlightTimeHours * fuelFlowKgPerHour;
        double subtotalTrip = tripCruiseFuelKg + climbFuelPenaltyKg;

        // 4. Contingency fuel (5% of trip fuel or minimum safe reserve)
        double contingencyFuelKg = Math.max(isJet ? 150.0 : 8.0, subtotalTrip * 0.05);

        // 5. Alternate / Mandatory Final Reserve Fuel (45 min IFR reserve = 0.75 * fuelFlow)
        double alternateReserveFuelKg = fuelFlowKgPerHour * 0.75;

        // 6. Total minimum ramp fuel required at engine start
        double totalRampFuel = taxiFuelKg + subtotalTrip + contingencyFuelKg + alternateReserveFuelKg;

        // 7. Total fuel endurance in hours
        double enduranceHours = totalRampFuel / fuelFlowKgPerHour;

        return new FuelCalculationResult(
                Math.round(taxiFuelKg * 10.0) / 10.0,
                Math.round(climbFuelPenaltyKg * 10.0) / 10.0,
                Math.round(tripCruiseFuelKg * 10.0) / 10.0,
                Math.round(contingencyFuelKg * 10.0) / 10.0,
                Math.round(alternateReserveFuelKg * 10.0) / 10.0,
                Math.round(totalRampFuel * 10.0) / 10.0,
                Math.round(enduranceHours * 100.0) / 100.0
        );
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
