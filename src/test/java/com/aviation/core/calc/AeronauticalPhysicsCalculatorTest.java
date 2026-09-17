package com.aviation.core.calc;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for AeronauticalPhysicsCalculator.
 *
 * Validates pressure altitude, ISA temperature, density altitude,
 * runway length adjustments, wind effects, and crab angle calculations.
 */
class AeronauticalPhysicsCalculatorTest {

    // =====================================================================
    // Pressure Altitude Tests
    // =====================================================================

    @Test
    void testPressureAltitudeStandardDaySeaLevel() {
        // Elevation 0 ft, Altimeter 29.92 inHg (standard day)
        int pa = AeronauticalPhysicsCalculator.calculatePressureAltitude(0, 29.92);
        assertEquals(0, pa, "Pressure altitude should be 0 ft on standard day at sea level");
    }

    @Test
    void testPressureAltitudeHighAltimeter() {
        // Elevation 0 ft, Altimeter 30.92 inHg (high pressure)
        int pa = AeronauticalPhysicsCalculator.calculatePressureAltitude(0, 30.92);
        assertEquals(-1000, pa, "High pressure should give negative pressure altitude");
    }

    @Test
    void testPressureAltitudeLowAltimeter() {
        // Elevation 0 ft, Altimeter 28.92 inHg (low pressure)
        int pa = AeronauticalPhysicsCalculator.calculatePressureAltitude(0, 28.92);
        assertEquals(1000, pa, "Low pressure should give positive pressure altitude");
    }

    @Test
    void testPressureAltitudeDenverStandardDay() {
        // Denver: 5434 ft elevation, 29.92 inHg
        int pa = AeronauticalPhysicsCalculator.calculatePressureAltitude(5434, 29.92);
        assertEquals(5434, pa, "Pressure altitude equals elevation on standard day");
    }

    @Test
    void testPressureAltitudeDenverHighPressure() {
        // Denver: 5434 ft elevation, 30.92 inHg
        int pa = AeronauticalPhysicsCalculator.calculatePressureAltitude(5434, 30.92);
        assertEquals(4434, pa, "High pressure reduces pressure altitude by 1000 ft");
    }

    // =====================================================================
    // ISA Temperature Tests
    // =====================================================================

    @Test
    void testISATemperatureSeaLevel() {
        double isa = AeronauticalPhysicsCalculator.calculateISATemperature(0);
        assertEquals(15.0, isa, 0.01, "ISA at sea level is 15°C");
    }

    @Test
    void testISATemperature1000ft() {
        double isa = AeronauticalPhysicsCalculator.calculateISATemperature(1000);
        assertEquals(13.02, isa, 0.01, "ISA at 1000 ft is 13.02°C");
    }

    @Test
    void testISATemperature5000ft() {
        double isa = AeronauticalPhysicsCalculator.calculateISATemperature(5000);
        assertEquals(5.10, isa, 0.01, "ISA at 5000 ft is 5.10°C");
    }

    @Test
    void testISATemperatureDenver() {
        double isa = AeronauticalPhysicsCalculator.calculateISATemperature(5434);
        assertEquals(4.24, isa, 0.01, "ISA at Denver (5434 ft) is ~4.24°C");
    }

    // =====================================================================
    // ISA Temperature Deviation Tests
    // =====================================================================

    @Test
    void testISATempDeviationStandard() {
        // OAT = ISA temp at sea level
        double dev = AeronauticalPhysicsCalculator.calculateISATemperatureDeviation(15.0, 0);
        assertEquals(0.0, dev, 0.01, "Zero deviation on standard day");
    }

    @Test
    void testISATempDeviationHotDay() {
        // OAT = 30°C at sea level (ISA = 15°C)
        double dev = AeronauticalPhysicsCalculator.calculateISATemperatureDeviation(30.0, 0);
        assertEquals(15.0, dev, 0.01, "Deviation +15°C on hot day");
    }

    @Test
    void testISATempDeviationColdDay() {
        // OAT = -10°C at sea level (ISA = 15°C)
        double dev = AeronauticalPhysicsCalculator.calculateISATemperatureDeviation(-10.0, 0);
        assertEquals(-25.0, dev, 0.01, "Deviation -25°C on cold day");
    }

    @Test
    void testISATempDeviationAtElevation() {
        // OAT = 30°C at Denver (5434 ft, ISA ~4.24°C)
        double dev = AeronauticalPhysicsCalculator.calculateISATemperatureDeviation(30.0, 5434);
        assertEquals(25.76, dev, 0.01, "Deviation ~25.8°C at Denver on hot day");
    }

    // =====================================================================
    // Density Altitude Tests
    // =====================================================================

    @Test
    void testDensityAltitudeStandardDaySeaLevel() {
        int da = AeronauticalPhysicsCalculator.calculateDensityAltitude(0, 29.92, 15.0);
        assertEquals(0, da, "DA = 0 ft at sea level standard day");
    }

    @Test
    void testDensityAltitudeHotDaySeaLevel() {
        // OAT = 30°C, SL, 29.92 inHg
        // PA = 0, ISA = 15°C, Dev = 15°C
        // DA = 0 + 118.8 * 15 = 1782 ft
        int da = AeronauticalPhysicsCalculator.calculateDensityAltitude(0, 29.92, 30.0);
        assertEquals(1782, da, "DA ~1782 ft on hot day at sea level");
    }

    @Test
    void testDensityAltitudeDenverHotDay() {
        // Denver: 5434 ft, 29.92 inHg, 30°C
        // PA = 5434, ISA = 4.24°C, Dev = 25.76°C
        // DA = 5434 + 118.8 * 25.76 = 5434 + 3060 = 8494 ft
        int da = AeronauticalPhysicsCalculator.calculateDensityAltitude(5434, 29.92, 30.0);
        assertEquals(8494, da, "DA ~8494 ft at Denver on hot day");
    }

    @Test
    void testDensityAltitudeColdDayNegative() {
        // OAT = -20°C, SL, 29.92 inHg
        // PA = 0, ISA = 15°C, Dev = -35°C
        // DA = 0 + 118.8 * (-35) = -4158 ft -> negative DA is possible (very cold dense air)
        int da = AeronauticalPhysicsCalculator.calculateDensityAltitude(0, 29.92, -20.0);
        assertEquals(-4158, da, "DA can be negative on very cold days");
    }

    @ParameterizedTest
    @CsvSource({
        "0, 29.92, 15.0, 0",        // Standard day sea level
        "1000, 29.92, 13.02, 1000", // Standard day at 1000 ft (ISA temp = 13.02°C)
        "5000, 29.92, 5.10, 5000",  // Standard day at 5000 ft (ISA temp = 5.10°C)
        "0, 30.92, 15.0, -1000",    // High pressure
        "0, 28.92, 15.0, 1000",     // Low pressure
    })
    void testDensityAltitudeVariations(double elevation, double altimeter, double temp, int expectedDA) {
        int da = AeronauticalPhysicsCalculator.calculateDensityAltitude(elevation, altimeter, temp);
        assertEquals(expectedDA, da);
    }

    // =====================================================================
    // Density Altitude Adjusted Runway Length Tests
    // =====================================================================

    @Test
    void testDAAdjustedLengthNoDA() {
        double adjusted = AeronauticalPhysicsCalculator.calculateDensityAltitudeAdjustedLength(5000, 0);
        assertEquals(5000, adjusted, 0.01, "No DA penalty at sea level standard day");
    }

    @Test
    void testDAAdjustedLengthNegativeDA() {
        double adjusted = AeronauticalPhysicsCalculator.calculateDensityAltitudeAdjustedLength(5000, -1000);
        assertEquals(5000, adjusted, 0.01, "No DA penalty for negative DA (dense air helps)");
    }

    @Test
    void testDAAdjustedLength1000ftDA() {
        // 10% penalty per 1000 ft DA
        double adjusted = AeronauticalPhysicsCalculator.calculateDensityAltitudeAdjustedLength(5000, 1000);
        assertEquals(5500, adjusted, 0.01, "10% penalty at 1000 ft DA");
    }

    @Test
    void testDAAdjustedLength3000ftDA() {
        // 30% penalty at 3000 ft DA
        double adjusted = AeronauticalPhysicsCalculator.calculateDensityAltitudeAdjustedLength(5000, 3000);
        assertEquals(6500, adjusted, 0.01, "30% penalty at 3000 ft DA");
    }

    @Test
    void testDAAdjustedLengthDenverHotDay() {
        // Denver hot day: DA ~8494 ft -> ~84.94% penalty
        double adjusted = AeronauticalPhysicsCalculator.calculateDensityAltitudeAdjustedLength(5000, 8494);
        assertEquals(9247, adjusted, 1.0, "84.94% penalty at 8494 ft DA");
    }

    // =====================================================================
    // Wind Adjusted Runway Length Tests
    // =====================================================================

    @Test
    void testWindAdjustedLengthCalm() {
        double adjusted = AeronauticalPhysicsCalculator.calculateWindAdjustedLength(5000, 0);
        assertEquals(5000, adjusted, 0.01, "No change in calm wind");
    }

    @Test
    void testWindAdjustedLengthHeadwind10kt() {
        // 1.1% reduction per kt headwind -> 11% reduction
        double adjusted = AeronauticalPhysicsCalculator.calculateWindAdjustedLength(5000, 10);
        assertEquals(4450, adjusted, 1.0, "11% reduction with 10kt headwind");
    }

    @Test
    void testWindAdjustedLengthHeadwind20kt() {
        // 22% reduction
        double adjusted = AeronauticalPhysicsCalculator.calculateWindAdjustedLength(5000, 20);
        assertEquals(3900, adjusted, 1.0, "22% reduction with 20kt headwind");
    }

    @Test
    void testWindAdjustedLengthTailwind10kt() {
        // 5% increase per kt tailwind -> 50% increase
        double adjusted = AeronauticalPhysicsCalculator.calculateWindAdjustedLength(5000, -10);
        assertEquals(7500, adjusted, 1.0, "50% increase with 10kt tailwind");
    }

    @Test
    void testWindAdjustedLengthTailwind5kt() {
        // 25% increase
        double adjusted = AeronauticalPhysicsCalculator.calculateWindAdjustedLength(5000, -5);
        assertEquals(6250, adjusted, 1.0, "25% increase with 5kt tailwind");
    }

    @Test
    void testWindAdjustedLengthHeadwindCap() {
        // Very strong headwind should not reduce below 50% of base
        double adjusted = AeronauticalPhysicsCalculator.calculateWindAdjustedLength(5000, 100);
        assertEquals(2500, adjusted, 1.0, "Capped at 50% minimum with extreme headwind");
    }

    // =====================================================================
    // Crab Angle Tests
    // =====================================================================

    @Test
    void testCrabAngleZeroCrosswind() {
        double angle = AeronauticalPhysicsCalculator.calculateCrabAngle(0, 130);
        assertEquals(0.0, angle, 0.1, "Zero crab angle with no crosswind");
    }

    @Test
    void testCrabAngleSmallCrosswind() {
        double angle = AeronauticalPhysicsCalculator.calculateCrabAngle(10, 130);
        // arcsin(10/130) = arcsin(0.0769) = 4.4°
        assertEquals(4.4, angle, 0.1);
    }

    @Test
    void testCrabAngleModerateCrosswind() {
        double angle = AeronauticalPhysicsCalculator.calculateCrabAngle(20, 130);
        // arcsin(20/130) = arcsin(0.1538) = 8.8°
        assertEquals(8.8, angle, 0.1);
    }

    @Test
    void testCrabAngleStrongCrosswind() {
        double angle = AeronauticalPhysicsCalculator.calculateCrabAngle(30, 130);
        // arcsin(30/130) = arcsin(0.2308) = 13.3°
        assertEquals(13.3, angle, 0.1);
    }

    @Test
    void testCrabAngleApproachSpeedEffect() {
        // Slower approach speed = larger crab angle for same crosswind
        double angleFast = AeronauticalPhysicsCalculator.calculateCrabAngle(20, 150);
        double angleSlow = AeronauticalPhysicsCalculator.calculateCrabAngle(20, 100);
        assertTrue(angleSlow > angleFast, "Slower approach speed requires larger crab angle");
    }

    @Test
    void testCrabAngleMaxCrosswind() {
        // Crosswind approaching approach speed
        double angle = AeronauticalPhysicsCalculator.calculateCrabAngle(120, 130);
        // arcsin(120/130) = arcsin(0.923) = 67.4°
        assertEquals(67.4, angle, 0.1);
    }

    @Test
    void testCrabAngleInvalidApproachSpeed() {
        double angle = AeronauticalPhysicsCalculator.calculateCrabAngle(10, 0);
        assertEquals(0.0, angle, "Zero angle when approach speed is invalid");
    }

    // =====================================================================
    // Integrated PhysicsMetrics Tests
    // =====================================================================

    @Test
    void testCalculateAllMetricsStandardDay() {
        var metrics = AeronauticalPhysicsCalculator.calculateAllMetrics(
                0, 29.92, 15.0, 5000, 0, 0, 130
        );

        assertEquals(0, metrics.pressureAltitudeFt());
        assertEquals(15.0, metrics.isaTemperatureC(), 0.01);
        assertEquals(0.0, metrics.isaDeviationC(), 0.01);
        assertEquals(0, metrics.densityAltitudeFt());
        assertEquals(5000, metrics.daAdjustedRequiredLengthFt(), 0.01);
        assertEquals(5000, metrics.windAndDaAdjustedRequiredLengthFt(), 0.01);
        assertEquals(0.0, metrics.crabAngleDeg(), 0.1);
        assertFalse(metrics.isHighDensityAltitude());
    }

    @Test
    void testCalculateAllMetricsHotHigh() {
        // Denver-like: 5434 ft, hot day 30°C
        var metrics = AeronauticalPhysicsCalculator.calculateAllMetrics(
                5434, 29.92, 30.0, 5000, 20, 10, 130
        );

        assertEquals(5434, metrics.pressureAltitudeFt());
        assertEquals(8494, metrics.densityAltitudeFt());
        assertEquals(25.76, metrics.isaDeviationC(), 0.01);
        assertTrue(metrics.isHighDensityAltitude());
        // DA adjusted: 5000 * (1 + 8.494 * 0.1) = 5000 * 1.8494 = 9247
        assertEquals(9247, metrics.daAdjustedRequiredLengthFt(), 1.0);
        // Wind adjusted (10kt headwind): 9247 * 0.89 = 8230
        assertEquals(8230, metrics.windAndDaAdjustedRequiredLengthFt(), 1.0);
        // Crab angle: arcsin(20/130) = 8.8°
        assertEquals(8.8, metrics.crabAngleDeg(), 0.1);
    }

    @Test
    void testCalculateAllMetricsTailwindScenario() {
        var metrics = AeronauticalPhysicsCalculator.calculateAllMetrics(
                0, 29.92, 15.0, 5000, 0, -5, 130
        );

        // Tailwind increases required length
        assertTrue(metrics.windAndDaAdjustedRequiredLengthFt() > metrics.daAdjustedRequiredLengthFt());
    }
}