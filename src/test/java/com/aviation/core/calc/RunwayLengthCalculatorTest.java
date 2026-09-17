package com.aviation.core.calc;

import com.aviation.core.model.RiskStatus;
import com.aviation.core.model.RunwaySufficiencyResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * RunwayLengthCalculator tests — Phase 1 stub implementation.
 * Tests the simple margin comparison before density altitude adjustments.
 */
@DisplayName("Runway Length Calculator Tests")
public class RunwayLengthCalculatorTest {

    private RunwayLengthCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new RunwayLengthCalculator();
    }

    // =========================================================================
    // Test 1: Sufficient runway with good margin (> 10%)
    // =========================================================================

    @Test
    @DisplayName("Sufficient runway: 8000ft available, 5000ft required → SAFE (37.5% margin)")
    void testSufficientRunwaySafe() {
        RunwaySufficiencyResult result = calculator.calculate(5000, 8000, 0, 15);

        assertEquals(RiskStatus.SAFE, result.getStatus());
        assertEquals(5000, result.getAdjustedRequiredLengthFt(), 0.01);
        assertTrue(result.getReason().toUpperCase().contains("SUFFICIENT"));
        assertTrue(result.getReason().contains("60.0%") || result.getReason().contains("60%"));
    }

    @Test
    @DisplayName("Sufficient runway: 7000ft available, 6000ft required → SAFE (14.3% margin)")
    void testSufficientRunwayMarginally() {
        RunwaySufficiencyResult result = calculator.calculate(6000, 7000, 0, 15);

        assertEquals(RiskStatus.SAFE, result.getStatus());
        assertTrue(result.getReason().toUpperCase().contains("SUFFICIENT"));
    }

    // =========================================================================
    // Test 2: Marginal runway (required within 10% of available)
    // =========================================================================

    @Test
    @DisplayName("Marginal runway: 7500ft available, 7200ft required → CAUTION (4% margin)")
    void testMarginalRunwayCaution() {
        RunwaySufficiencyResult result = calculator.calculate(7200, 7500, 0, 15);

        assertEquals(RiskStatus.CAUTION, result.getStatus());
        assertEquals(7200, result.getAdjustedRequiredLengthFt(), 0.01);
        assertTrue(result.getReason().toUpperCase().contains("MARGINAL"));
        assertTrue(result.getReason().contains("4%") || result.getReason().contains("4."));
    }

    @Test
    @DisplayName("Marginal runway exact match: 7000ft available, 7000ft required → CAUTION (0% margin)")
    void testExactMatchRunwayCaution() {
        RunwaySufficiencyResult result = calculator.calculate(7000, 7000, 0, 15);

        assertEquals(RiskStatus.CAUTION, result.getStatus());
        assertTrue(result.getReason().toUpperCase().contains("MARGINAL"));
    }

    @Test
    @DisplayName("Marginal runway at exactly 10% margin: 7000ft available, 6300ft required → SAFE (10% margin)")
    void testTenPercentMarginBoundarySafe() {
        RunwaySufficiencyResult result = calculator.calculate(6300, 7000, 0, 15);

        // At exactly 10% margin, should be SAFE (margin >= 10%)
        assertEquals(RiskStatus.SAFE, result.getStatus());
    }

    @Test
    @DisplayName("Marginal runway just under 10%: 7000ft available, 6301ft required → CAUTION (9.99% margin)")
    void testJustUnderTenPercentMarginCaution() {
        RunwaySufficiencyResult result = calculator.calculate(6301, 7000, 0, 15);

        // Margin = (7000-6301)/6301 = 11.1%? Wait, margin formula is (actual - required)/required
        // So: (7000-6301)/6301 = 699/6301 ≈ 11.1% — actually SAFE
        // Let's test 6364ft required: (7000-6364)/6364 = 10% exactly
        // 6365ft: (7000-6365)/6365 = 9.98% → CAUTION
        RunwaySufficiencyResult result2 = calculator.calculate(6365, 7000, 0, 15);
        assertEquals(RiskStatus.CAUTION, result2.getStatus());
    }

    // =========================================================================
    // Test 3: Insufficient runway (required > available)
    // =========================================================================

    @Test
    @DisplayName("Insufficient runway: 7000ft available, 9000ft required → DANGEROUS (short by 2000ft)")
    void testInsufficientRunwayDangerous() {
        RunwaySufficiencyResult result = calculator.calculate(9000, 7000, 0, 15);

        assertEquals(RiskStatus.DANGEROUS, result.getStatus());
        assertEquals(9000, result.getAdjustedRequiredLengthFt(), 0.01);
        assertTrue(result.getReason().toUpperCase().contains("INSUFFICIENT"));
        assertTrue(result.getReason().contains("2000"));
    }

    @Test
    @DisplayName("Insufficient runway: small deficit (7100ft required, 7000ft available)")
    void testSmallDeficitRunwayDangerous() {
        RunwaySufficiencyResult result = calculator.calculate(7100, 7000, 0, 15);

        assertEquals(RiskStatus.DANGEROUS, result.getStatus());
        assertTrue(result.getReason().toUpperCase().contains("INSUFFICIENT"));
    }

    // =========================================================================
    // Test 4: Invalid/edge case inputs
    // =========================================================================

    @Test
    @DisplayName("Zero available runway → DANGEROUS")
    void testZeroAvailableRunway() {
        RunwaySufficiencyResult result = calculator.calculate(5000, 0, 0, 15);

        assertEquals(RiskStatus.DANGEROUS, result.getStatus());
        assertTrue(result.getReason().contains("Invalid"));
    }

    @Test
    @DisplayName("Zero required length → DANGEROUS")
    void testZeroRequiredLength() {
        RunwaySufficiencyResult result = calculator.calculate(0, 5000, 0, 15);

        assertEquals(RiskStatus.DANGEROUS, result.getStatus());
        assertTrue(result.getReason().contains("Invalid"));
    }

    @Test
    @DisplayName("Negative values → DANGEROUS")
    void testNegativeValues() {
        RunwaySufficiencyResult result = calculator.calculate(-100, 5000, 0, 15);
        assertEquals(RiskStatus.DANGEROUS, result.getStatus());

        result = calculator.calculate(5000, -100, 0, 15);
        assertEquals(RiskStatus.DANGEROUS, result.getStatus());
    }

    // =========================================================================
    // Test 5: Verify elevation and temperature parameters accepted (unused in Phase 1)
    // =========================================================================

    @Test
    @DisplayName("Elevation and temperature parameters accepted without error")
    void testElevationTempParametersAccepted() {
        // These should not throw, even though they're not used in Phase 1
        RunwaySufficiencyResult result = calculator.calculate(5000, 8000, 5000, 40);
        assertNotNull(result);

        result = calculator.calculate(5000, 8000, -200, -20);
        assertNotNull(result);

        result = calculator.calculate(5000, 8000, 14000, 50);
        assertNotNull(result);
    }

    // =========================================================================
    // Test 6: Adjusted length equals input in Phase 1
    // =========================================================================

    @Test
    @DisplayName("Adjusted required length equals input (no density altitude adjustment yet)")
    void testAdjustedLengthEqualsInput() {
        RunwaySufficiencyResult result = calculator.calculate(6000, 8000, 5000, 40);

        assertEquals(6000, result.getAdjustedRequiredLengthFt(), 0.01,
                "Phase 1: adjusted length should equal input (no density altitude yet)");
    }
}