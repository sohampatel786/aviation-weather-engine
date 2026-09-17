package com.aviation.core.calc;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("GeodesicCalculator Unit Tests - Haversine Distance & Bearing")
class GeodesicCalculatorTest {

    @Test
    @DisplayName("Calculate distance between Delhi (VIDP) and Mumbai (VABB)")
    void testDelhiToMumbaiDistance() {
        // VIDP: 28.5562° N, 77.1000° E
        // VABB: 19.0896° N, 72.8656° E
        double distanceNm = GeodesicCalculator.calculateDistanceNm(28.5562, 77.1000, 19.0896, 72.8656);

        // Actual airway distance is ~610 - 625 Nautical Miles
        assertTrue(distanceNm > 600 && distanceNm < 630, "Distance should be ~615 NM, got: " + distanceNm);
    }

    @Test
    @DisplayName("Calculate initial forward bearing from Delhi to Mumbai (South-Southwest)")
    void testDelhiToMumbaiBearing() {
        int bearing = GeodesicCalculator.calculateBearing(28.5562, 77.1000, 19.0896, 72.8656);

        // SSW bearing is approximately 200° - 210°
        assertTrue(bearing >= 195 && bearing <= 215, "Bearing should be ~204°, got: " + bearing);
    }

    @Test
    @DisplayName("Distance to identical coordinate is 0 NM")
    void testZeroDistance() {
        double dist = GeodesicCalculator.calculateDistanceNm(28.5562, 77.1000, 28.5562, 77.1000);
        assertEquals(0.0, dist, 0.1);
    }
}
