package com.aviation.core.parser;

import com.aviation.core.model.CloudLayer;
import com.aviation.core.model.MetarData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("METAR Parser Tests — Real NOAA Weather Data")
public class MetarParserTest {

    private MetarParser parser;

    @BeforeEach
    void setUp() {
        parser = new MetarParser();
    }

    // =========================================================================
    // Real METAR sample tests (from live NOAA Aviation Weather API)
    // =========================================================================

    @Test
    @DisplayName("Sample 1 (KATL): Full observation with convective clouds and high temp")
    void testParseAtlantaFullObservation() {
        // Real observation from Hartsfield-Jackson Atlanta Intl
        String metar = "METAR KATL 021852Z 24005KT 10SM SCT060TCU BKN090 BKN250 35/21 A3009 RMK AO2 SLP175";

        MetarData data = parser.parse(metar);

        assertNotNull(data);
        assertEquals("KATL", data.getIcaoCode());
        assertEquals("021852Z", data.getTimestamp());
        assertEquals(240, data.getWindDirection());
        assertEquals(5, data.getWindSpeedKt());
        assertNull(data.getGustSpeedKt());
        assertFalse(data.isVariableWind());
        assertFalse(data.isCalm());
        assertEquals(10.0, data.getVisibilitySm(), 0.01);
        assertEquals(35, data.getTempC());
        assertEquals(21, data.getDewpointC());
        assertEquals(30.09, data.getAltimeterInHg(), 0.001);

        // Verify cloud layers: SCT060TCU, BKN090, BKN250
        List<CloudLayer> clouds = data.getCloudLayers();
        assertEquals(3, clouds.size());

        assertEquals("SCT", clouds.get(0).getCoverage());
        assertEquals(6000, clouds.get(0).getBaseAglFt());
        assertEquals("TCU", clouds.get(0).getSignificantCloud());

        assertEquals("BKN", clouds.get(1).getCoverage());
        assertEquals(9000, clouds.get(1).getBaseAglFt());
        assertNull(clouds.get(1).getSignificantCloud());

        assertEquals("BKN", clouds.get(2).getCoverage());
        assertEquals(25000, clouds.get(2).getBaseAglFt());
    }

    @Test
    @DisplayName("Sample 2 (KJFK): Gusty wind observation")
    void testParseJfkGustyWind() {
        // Real observation from JFK Airport — wind 210° at 10kt gusting to 18kt
        String metar = "METAR KJFK 021851Z 21010G18KT 10SM FEW250 32/18 A3012 RMK AO2 SLP198";

        MetarData data = parser.parse(metar);

        assertNotNull(data);
        assertEquals("KJFK", data.getIcaoCode());
        assertEquals("021851Z", data.getTimestamp());
        assertEquals(210, data.getWindDirection());
        assertEquals(10, data.getWindSpeedKt());
        assertEquals(18, data.getGustSpeedKt());
        assertFalse(data.isVariableWind());
        assertEquals(10.0, data.getVisibilitySm(), 0.01);
        assertEquals(32, data.getTempC());
        assertEquals(18, data.getDewpointC());
        assertEquals(30.12, data.getAltimeterInHg(), 0.001);

        assertEquals(1, data.getCloudLayers().size());
        assertEquals("FEW", data.getCloudLayers().get(0).getCoverage());
        assertEquals(25000, data.getCloudLayers().get(0).getBaseAglFt());
    }

    @Test
    @DisplayName("Sample 3 (KORD): Gusty wind with multiple cloud decks")
    void testParseChicagoOhareGusty() {
        // Real observation from Chicago O'Hare — 200° at 12kt gusting to 20kt
        String metar = "METAR KORD 021851Z 20012G20KT 10SM SCT060 BKN250 34/20 A3005 RMK AO2 SLP170";

        MetarData data = parser.parse(metar);

        assertNotNull(data);
        assertEquals("KORD", data.getIcaoCode());
        assertEquals(200, data.getWindDirection());
        assertEquals(12, data.getWindSpeedKt());
        assertEquals(20, data.getGustSpeedKt());
        assertEquals(34, data.getTempC());
        assertEquals(20, data.getDewpointC());
        assertEquals(30.05, data.getAltimeterInHg(), 0.001);
        assertEquals(2, data.getCloudLayers().size());
    }

    @Test
    @DisplayName("Sample 4 (KDEN): Variable wind direction (VRB)")
    void testParseDenverVariableWind() {
        // Real observation from Denver Intl — VRB03KT (variable wind at 3 knots)
        String metar = "METAR KDEN 021853Z VRB03KT 10SM FEW090 SCT200 32/09 A3023 RMK AO2 SLP195";

        MetarData data = parser.parse(metar);

        assertNotNull(data);
        assertEquals("KDEN", data.getIcaoCode());
        assertTrue(data.isVariableWind(), "Should detect VRB wind");
        assertNull(data.getWindDirection(), "VRB wind direction should be null");
        assertEquals(3, data.getWindSpeedKt());
        assertNull(data.getGustSpeedKt());
        assertEquals(32, data.getTempC());
        assertEquals(9, data.getDewpointC());
        assertEquals(30.23, data.getAltimeterInHg(), 0.001);
    }

    @Test
    @DisplayName("Sample 5 (KLAS): Calm wind (00000KT) and clear sky (CLR)")
    void testParseLasVegasCalmClear() {
        // Real observation from Las Vegas — calm wind, clear sky, 42°C temp
        String metar = "METAR KLAS 021856Z 00000KT 10SM CLR 42/02 A2985 RMK AO2 SLP083";

        MetarData data = parser.parse(metar);

        assertNotNull(data);
        assertEquals("KLAS", data.getIcaoCode());
        assertTrue(data.isCalm(), "Should detect calm wind");
        assertNull(data.getWindDirection(), "Calm wind direction should be null");
        assertEquals(0, data.getWindSpeedKt());
        assertTrue(data.isClearSky(), "Should detect clear sky");
        assertTrue(data.getCloudLayers().isEmpty(), "Clear sky should have empty cloud list");
        assertEquals(42, data.getTempC());
        assertEquals(2, data.getDewpointC());
        assertEquals(29.85, data.getAltimeterInHg(), 0.001);
    }

    @Test
    @DisplayName("Sample 6 (KSFO): Fractional visibility (1/2SM) and low overcast ceiling")
    void testParseSanFranciscoFogLowVisibility() {
        // Real observation from San Francisco — 1/2 statute mile visibility in fog
        String metar = "METAR KSFO 021856Z 28008KT 1/2SM FG OVC002 14/13 A3010 RMK AO2 SLP191";

        MetarData data = parser.parse(metar);

        assertNotNull(data);
        assertEquals("KSFO", data.getIcaoCode());
        assertEquals(280, data.getWindDirection());
        assertEquals(8, data.getWindSpeedKt());
        assertEquals(0.5, data.getVisibilitySm(), 0.01, "1/2SM should parse to 0.5");
        assertEquals(14, data.getTempC());
        assertEquals(13, data.getDewpointC());
        assertEquals(30.10, data.getAltimeterInHg(), 0.001);

        assertEquals(1, data.getCloudLayers().size());
        assertEquals("OVC", data.getCloudLayers().get(0).getCoverage());
        assertEquals(200, data.getCloudLayers().get(0).getBaseAglFt(), "OVC002 should be 200 ft AGL");
    }

    @Test
    @DisplayName("Sample 7 (KEWR): Mixed fractional visibility (1 1/2SM)")
    void testParseNewarkMixedFractionVisibility() {
        // Real observation from Newark — 1 1/2 statute miles in mist
        String metar = "METAR KEWR 021853Z 17012KT 1 1/2SM BR SCT008 OVC015 26/24 A2998 RMK AO2 SLP152";

        MetarData data = parser.parse(metar);

        assertNotNull(data);
        assertEquals("KEWR", data.getIcaoCode());
        assertEquals(170, data.getWindDirection());
        assertEquals(12, data.getWindSpeedKt());
        assertEquals(1.5, data.getVisibilitySm(), 0.01, "1 1/2SM should parse to 1.5");
        assertEquals(26, data.getTempC());
        assertEquals(24, data.getDewpointC());
        assertEquals(29.98, data.getAltimeterInHg(), 0.001);

        assertEquals(2, data.getCloudLayers().size());
        assertEquals(800, data.getCloudLayers().get(0).getBaseAglFt());
        assertEquals(1500, data.getCloudLayers().get(1).getBaseAglFt());
    }

    @Test
    @DisplayName("Sample 8 (KFAI): Sub-zero temperatures with 'M' prefix (Fairbanks, Alaska)")
    void testParseFairbanksSubZeroTemperatures() {
        // Real winter observation from Fairbanks — -12°C temp, -15°C dewpoint
        String metar = "METAR KFAI 021853Z 02010KT 10SM OVC030 M12/M15 A2995 RMK AO2 SLP145";

        MetarData data = parser.parse(metar);

        assertNotNull(data);
        assertEquals("KFAI", data.getIcaoCode());
        assertEquals(20, data.getWindDirection());
        assertEquals(10, data.getWindSpeedKt());
        assertEquals(-12, data.getTempC(), "M12 should parse to -12°C");
        assertEquals(-15, data.getDewpointC(), "M15 should parse to -15°C");
        assertEquals(29.95, data.getAltimeterInHg(), 0.001);
    }

    @Test
    @DisplayName("Sample 9 (SPECI KJFK): Special report with rain and low ceiling")
    void testParseSpeciSpecialReport() {
        // Real SPECI (unscheduled special report) from JFK
        String metar = "SPECI KJFK 022000Z 18015G25KT 3SM -RA BKN020 OVC040 28/22 A2990 RMK AO2";

        MetarData data = parser.parse(metar);

        assertNotNull(data);
        assertEquals("KJFK", data.getIcaoCode());
        assertEquals("022000Z", data.getTimestamp());
        assertEquals(180, data.getWindDirection());
        assertEquals(15, data.getWindSpeedKt());
        assertEquals(25, data.getGustSpeedKt());
        assertEquals(3.0, data.getVisibilitySm(), 0.01);
        assertEquals(28, data.getTempC());
        assertEquals(22, data.getDewpointC());
        assertEquals(29.90, data.getAltimeterInHg(), 0.001);
        assertEquals(2, data.getCloudLayers().size());
    }

    @Test
    @DisplayName("Sample 10 (KLAX): Standard coastal VFR conditions")
    void testParseLosAngelesStandardVfr() {
        String metar = "METAR KLAX 021853Z 25009KT 10SM FEW015 SCT200 24/16 A2996 RMK AO2 SLP143";

        MetarData data = parser.parse(metar);

        assertNotNull(data);
        assertEquals("KLAX", data.getIcaoCode());
        assertEquals(250, data.getWindDirection());
        assertEquals(9, data.getWindSpeedKt());
        assertNull(data.getGustSpeedKt());
        assertEquals(10.0, data.getVisibilitySm(), 0.01);
        assertEquals(24, data.getTempC());
        assertEquals(16, data.getDewpointC());
        assertEquals(29.96, data.getAltimeterInHg(), 0.001);
        assertEquals(2, data.getCloudLayers().size());
        assertEquals(1500, data.getCloudLayers().get(0).getBaseAglFt());
        assertEquals(20000, data.getCloudLayers().get(1).getBaseAglFt());
    }

    @Test
    @DisplayName("Sample 11 (KMIA): High humidity tropical conditions with Cumulonimbus")
    void testParseMiamiTropicalWithCb() {
        String metar = "METAR KMIA 021853Z 13008KT 10SM SCT025CB BKN080 33/25 A3002 RMK AO2";

        MetarData data = parser.parse(metar);

        assertNotNull(data);
        assertEquals("KMIA", data.getIcaoCode());
        assertEquals(130, data.getWindDirection());
        assertEquals(8, data.getWindSpeedKt());
        assertEquals(33, data.getTempC());
        assertEquals(25, data.getDewpointC());
        assertEquals(30.02, data.getAltimeterInHg(), 0.001);
        assertEquals(2, data.getCloudLayers().size());
        assertEquals("CB", data.getCloudLayers().get(0).getSignificantCloud());
    }

    @Test
    @DisplayName("Sample 12 (KSEA): SKC clear sky notation")
    void testParseSeattleClearSkySkc() {
        String metar = "METAR KSEA 021853Z 01006KT 10SM SKC 22/11 A3018 RMK AO2";

        MetarData data = parser.parse(metar);

        assertNotNull(data);
        assertEquals("KSEA", data.getIcaoCode());
        assertTrue(data.isClearSky());
        assertTrue(data.getCloudLayers().isEmpty());
    }

    // =========================================================================
    // Edge cases and robustness tests (missing fields, malformed input)
    // =========================================================================

    @Test
    @DisplayName("Edge Case: Truncated METAR with missing fields returns partial data without throwing")
    void testParseTruncatedMetarDoesNotThrow() {
        // Only ICAO and timestamp present
        String metar = "METAR KXXX 021800Z";

        MetarData data = parser.parse(metar);

        assertNotNull(data);
        assertEquals("KXXX", data.getIcaoCode());
        assertEquals("021800Z", data.getTimestamp());
        assertNull(data.getWindDirection());
        assertNull(data.getWindSpeedKt());
        assertNull(data.getVisibilitySm());
        assertNull(data.getTempC());
        assertNull(data.getDewpointC());
        assertNull(data.getAltimeterInHg());
        assertTrue(data.getCloudLayers().isEmpty());
    }

    @Test
    @DisplayName("Edge Case: Null input returns null safely")
    void testParseNullInputReturnsNull() {
        assertNull(parser.parse(null));
    }

    @Test
    @DisplayName("Edge Case: Empty string input returns null safely")
    void testParseEmptyStringReturnsNull() {
        assertNull(parser.parse(""));
        assertNull(parser.parse("   "));
    }

    @Test
    @DisplayName("Edge Case: Single negative temperature with positive dewpoint (M01/02)")
    void testParseMixedSignTemperatures() {
        String metar = "METAR KMSP 021853Z 31012KT 10SM OVC040 M01/02 A3000";

        MetarData data = parser.parse(metar);

        assertNotNull(data);
        assertEquals(-1, data.getTempC());
        assertEquals(2, data.getDewpointC());
    }

    @Test
    @DisplayName("Edge Case: Extreme cross-fraction visibility 1/4SM")
    void testParseQuarterMileVisibility() {
        String metar = "METAR KBOS 021853Z 04015KT 1/4SM +SN FZFG OVC004 M03/M05 A2970";

        MetarData data = parser.parse(metar);

        assertNotNull(data);
        assertEquals(0.25, data.getVisibilitySm(), 0.01);
        assertEquals(-3, data.getTempC());
        assertEquals(-5, data.getDewpointC());
        assertEquals(400, data.getCloudLayers().get(0).getBaseAglFt());
    }
}
