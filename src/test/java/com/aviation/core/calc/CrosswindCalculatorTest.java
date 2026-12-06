package com.aviation.core.calc;

import com.aviation.core.model.CrosswindResult;
import com.aviation.core.model.MetarData;
import com.aviation.core.model.RiskStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * CrosswindCalculator tests using MetarData objects.
 * Tests cover direct crosswind, headwind/tailwind, VRB uncertainty, calm wind,
 * angle normalization, gust handling, and all three risk statuses.
 */
@DisplayName("Crosswind Calculator Tests")
public class CrosswindCalculatorTest {

    private CrosswindCalculator calculator;
    private MetarData metar;

    @BeforeEach
    void setUp() {
        calculator = new CrosswindCalculator();
        metar = new MetarData();
    }

    // =========================================================================
    // Helper to create a MetarData with specific wind parameters
    // =========================================================================

    private MetarData makeMetar(int windDir, int windSpeed, Integer gustSpeed, boolean isVariable, boolean isCalm) {
        MetarData m = new MetarData();
        if (isCalm) {
            m.setCalm(true);
            m.setWindSpeedKt(0);
            m.setWindDirection(null);
        } else if (isVariable) {
            m.setVariableWind(true);
            m.setWindSpeedKt(windSpeed);
            m.setWindDirection(null);
        } else {
            m.setWindDirection(windDir);
            m.setWindSpeedKt(windSpeed);
            m.setVariableWind(false);
            m.setCalm(false);
        }
        if (gustSpeed != null) {
            m.setGustSpeedKt(gustSpeed);
        }
        return m;
    }

    // =========================================================================
    // Test 1: Direct crosswind (90° angle) — runway 18 (180°), wind from 270°
    // =========================================================================

    @Test
    @DisplayName("Direct 90° crosswind: 20kt wind on RWY 18 gives ~20kt crosswind")
    void testDirectCrosswind90Degrees() {
        // Wind from 270° (west), runway 18 (south) = 90° difference
        MetarData m = makeMetar(270, 20, null, false, false);
        CrosswindResult result = calculator.calculate(m, 180, 25); // limit 25 kt

        assertEquals(20.0, result.getCrosswindKt(), 0.05, "sin(90°) = 1.0");
        assertNull(result.getGustCrosswindKt());
        assertEquals(RiskStatus.CAUTION, result.getStatus(), "20kt is 80% of 25kt limit → CAUTION");
        assertTrue(result.getReason().contains("180°") && result.getReason().contains("270°"));
        assertFalse(result.isUncertainWind());
    }

    // =========================================================================
    // Test 2: Pure headwind (0° angle) — runway 36 (360°), wind from 360°
    // =========================================================================

    @Test
    @DisplayName("Pure headwind (0°): 15kt wind on RWY 36 gives ~0kt crosswind")
    void testPureHeadwindZeroDegrees() {
        // Wind from 360° (north), runway 36 (north) = 0° difference
        MetarData m = makeMetar(360, 15, null, false, false);
        CrosswindResult result = calculator.calculate(m, 360, 20);

        assertEquals(0.0, result.getCrosswindKt(), 0.01, "sin(0°) = 0");
        assertEquals(RiskStatus.SAFE, result.getStatus());
        assertTrue(result.getReason().contains("0°") || result.getReason().contains("360°") || result.getReason().contains("headwind"));
    }

    // =========================================================================
    // Test 3: 45° angle — runway 18 (180°), wind from 225°
    // =========================================================================

    @Test
    @DisplayName("45° angle: 20kt wind gives ~14.14kt crosswind (20 * sin(45))")
    void testAngle45Degrees() {
        MetarData m = makeMetar(225, 20, null, false, false);
        CrosswindResult result = calculator.calculate(m, 180, 25);

        double expected = 20.0 * Math.sin(Math.toRadians(45));
        assertEquals(expected, result.getCrosswindKt(), 0.05, "sin(45°) ≈ 0.707");
        assertEquals(RiskStatus.SAFE, result.getStatus(), "14.14kt < 60% of 25kt (15kt) → SAFE");
    }

    // =========================================================================
    // Test 4: Variable wind (VRB) — uncertainty flag and conservative estimate
    // =========================================================================

    @Test
    @DisplayName("Variable wind (VRB): 10kt wind uses conservative 0.7 factor")
    void testVariableWindUncertainty() {
        MetarData m = makeMetar(0, 10, null, true, false); // direction 0, isVariable=true
        CrosswindResult result = calculator.calculate(m, 180, 15);

        // Should use 10 * 0.7 = 7kt
        assertEquals(7.0, result.getCrosswindKt(), 0.05, "VRB conservative factor = 0.7");
        assertTrue(result.isUncertainWind(), "VRB should set uncertainWind flag");
        assertTrue(result.getReason().toLowerCase().contains("variable") ||
                   result.getReason().toLowerCase().contains("uncertain"),
                   "Reason should mention variable wind / uncertainty");
        assertEquals(RiskStatus.SAFE, result.getStatus(), "7kt < 60% of 15kt (9kt) → SAFE");
    }

    // =========================================================================
    // Test 5: Calm wind (00000KT)
    // =========================================================================

    @Test
    @DisplayName("Calm wind (00000KT): returns SAFE with zero crosswind")
    void testCalmWind() {
        MetarData m = makeMetar(0, 0, null, false, true);
        CrosswindResult result = calculator.calculate(m, 270, 20);

        assertEquals(0.0, result.getCrosswindKt(), 0.01);
        assertEquals(RiskStatus.SAFE, result.getStatus());
        assertTrue(result.getReason().toLowerCase().contains("calm"));
    }

    // =========================================================================
    // Test 6: Exceeds limit → DANGEROUS
    // =========================================================================

    @Test
    @DisplayName("Crosswind exceeds aircraft limit: 30kt on 20kt limit → DANGEROUS")
    void testExceedsLimitDangerous() {
        MetarData m = makeMetar(270, 30, null, false, false); // 90° crosswind
        CrosswindResult result = calculator.calculate(m, 180, 20);

        assertEquals(30.0, result.getCrosswindKt(), 0.05);
        assertEquals(RiskStatus.DANGEROUS, result.getStatus());
        assertTrue(result.getReason().toUpperCase().contains("EXCEEDS"));
    }

    // =========================================================================
    // Test 7: Near limit (60-100%) → CAUTION
    // =========================================================================

    @Test
    @DisplayName("Crosswind near limit (75%): 20kt on 22kt limit → CAUTION")
    void testNearLimitCaution() {
        MetarData m = makeMetar(270, 20, null, false, false);
        CrosswindResult result = calculator.calculate(m, 180, 22);

        // 20/22 = 90.9% of limit, > 60% → CAUTION
        assertEquals(RiskStatus.CAUTION, result.getStatus());
        assertTrue(result.getReason().contains("Approaching"));
    }

    // =========================================================================
    // Test 8: Gusty crosswind — gust exceeds limit even if steady doesn't
    // =========================================================================

    @Test
    @DisplayName("Gusty crosswind: steady 15kt, gust 25kt on 20kt limit → DANGEROUS")
    void testGustyCrosswindExceedsLimit() {
        MetarData m = makeMetar(270, 15, 25, false, false);
        CrosswindResult result = calculator.calculate(m, 180, 20);

        assertEquals(15.0, result.getCrosswindKt(), 0.05);
        assertEquals(25.0, result.getGustCrosswindKt(), 0.05);
        assertEquals(RiskStatus.DANGEROUS, result.getStatus(),
                "Gust crosswind (25kt) exceeds limit (20kt) → DANGEROUS");
    }

    // =========================================================================
    // Test 9: Angle normalization > 180°
    // =========================================================================

    @Test
    @DisplayName("Angle normalization: wind from 10°, runway 350° (360-10=20° diff)")
    void testAngleNormalizationOver180() {
        // Wind from 10° (north-northeast), runway 35 (350°)
        // Raw difference = |10 - 350| = 340, normalized = 360 - 340 = 20°
        MetarData m = makeMetar(10, 15, null, false, false);
        CrosswindResult result = calculator.calculate(m, 350, 20);

        double expected = 15.0 * Math.sin(Math.toRadians(20));
        assertEquals(expected, result.getCrosswindKt(), 0.05, "Normalized angle should be 20°");
        assertEquals(RiskStatus.SAFE, result.getStatus());
    }

    // =========================================================================
    // Test 10: Pure tailwind (180°) — zero crosswind component
    // =========================================================================

    @Test
    @DisplayName("Pure tailwind (180°): wind from 180° on RWY 36 gives 0 crosswind")
    void testTailwindComponent() {
        MetarData m = makeMetar(180, 10, null, false, false);
        CrosswindResult result = calculator.calculate(m, 360, 20);

        assertEquals(0.0, result.getCrosswindKt(), 0.01, "sin(180°) = 0");
        assertEquals(RiskStatus.SAFE, result.getStatus());
    }

    // =========================================================================
    // Test 11: 30° angle crosswind
    // =========================================================================

    @Test
    @DisplayName("30° angle: 20kt wind gives 10kt crosswind (20 * sin(30))")
    void testAngle30Degrees() {
        MetarData m = makeMetar(210, 20, null, false, false); // 30° off runway 18 (180°)
        CrosswindResult result = calculator.calculate(m, 180, 20);

        double expected = 20.0 * Math.sin(Math.toRadians(30)); // = 10.0
        assertEquals(expected, result.getCrosswindKt(), 0.05);
        assertEquals(RiskStatus.SAFE, result.getStatus(), "10kt is 50% of 20kt limit → SAFE");
    }

    // =========================================================================
    // Test 12: 135° angle — same as 45° (sin(135) = sin(45))
    // =========================================================================

    @Test
    @DisplayName("135° angle normalizes to 45°: sin(135°) = sin(45°) ≈ 0.707")
    void testAngle135NormalizesTo45() {
        MetarData m = makeMetar(315, 20, null, false, false); // 135° off runway 18
        CrosswindResult result = calculator.calculate(m, 180, 25);

        double expected = 20.0 * Math.sin(Math.toRadians(45));
        assertEquals(expected, result.getCrosswindKt(), 0.05);
    }

    // =========================================================================
    // Test 13: Crosswind exactly at 60% threshold
    // =========================================================================

    @Test
    @DisplayName("Exactly at 60% threshold: boundary between SAFE and CAUTION")
    void testAtSixtyPercentThreshold() {
        // 60% of 25kt = 15kt
        // We need angle such that sin(angle) = 15/20 = 0.75 → angle ≈ 48.59°
        // Use 15kt wind, limit 25, angle = 90° → crosswind = 15kt
        MetarData m = makeMetar(270, 15, null, false, false);
        CrosswindResult result = calculator.calculate(m, 180, 25);

        assertEquals(15.0, result.getCrosswindKt(), 0.05);
        assertEquals(RiskStatus.SAFE, result.getStatus(), "Exactly 60% should be SAFE (not CAUTION)");
    }

    // =========================================================================
    // Test 14: Crosswind just above 60% threshold
    // =========================================================================

    @Test
    @DisplayName("Just above 60%: 15.1kt on 25kt limit → CAUTION")
    void testJustAboveSixtyPercent() {
        // Need angle slightly > 48.59°, or use wind speed = 15.1 at 90°
        MetarData m = makeMetar(270, 16, null, false, false); // 16kt at 90°
        CrosswindResult result = calculator.calculate(m, 180, 25);

        assertEquals(16.0, result.getCrosswindKt(), 0.05);
        assertEquals(RiskStatus.CAUTION, result.getStatus(), "16/25 = 64% → CAUTION");
    }

    // =========================================================================
    // Test 15: Crosswind at exactly the limit
    // =========================================================================

    @Test
    @DisplayName("Crosswind exactly at limit (25kt on 25kt) → CAUTION (not DANGEROUS)")
    void testAtLimitIsCaution() {
        MetarData m = makeMetar(270, 25, null, false, false);
        CrosswindResult result = calculator.calculate(m, 180, 25);

        assertEquals(25.0, result.getCrosswindKt(), 0.05);
        assertEquals(RiskStatus.CAUTION, result.getStatus(),
                "Exactly at limit should be CAUTION, not DANGEROUS");
    }
}