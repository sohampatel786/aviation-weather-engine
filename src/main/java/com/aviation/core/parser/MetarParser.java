package com.aviation.core.parser;

import com.aviation.core.model.CloudLayer;
import com.aviation.core.model.MetarData;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses raw METAR observation strings using regex-based field extraction.
 * Handles edge cases: VRB/calm wind, fractional visibility, negative temps,
 * multiple cloud layers, and missing fields (returns null rather than throwing).
 */
public class MetarParser {

    // Pattern for ICAO code (4 characters, after METAR or SPECI prefix)
    private static final Pattern ICAO_PATTERN = Pattern.compile(
            "(?:METAR|SPECI)\\s+([A-Z][A-Z0-9]{3})\\s"
    );


    // Pattern for timestamp (DDHHMM followed by Z)
    private static final Pattern TIMESTAMP_PATTERN = Pattern.compile(
            "(\\d{6}Z)"
    );

    // Pattern for wind: direction (VRB or 3 digits), speed (2-3 digits), optional gust, KT
    private static final Pattern WIND_PATTERN = Pattern.compile(
            "(VRB|\\d{3})(\\d{2,3})(?:G(\\d{2,3}))?KT"
    );

    // Pattern for visibility: handles "10SM", "3SM", "1/2SM", "1 1/2SM"
    // Also handles "10+" and similar variants
    private static final Pattern VISIBILITY_PATTERN = Pattern.compile(
            "(?<whole>\\d+)?\\s*(?<num>\\d+)/(?<den>\\d+)SM|(?<integer>\\d+)\\+?SM"
    );

    // Pattern for cloud layers: coverage code + 3-digit altitude + optional CB/TCU
    private static final Pattern CLOUD_PATTERN = Pattern.compile(
            "(FEW|SCT|BKN|OVC)(\\d{3})(CB|TCU)?"
    );

    // Pattern for clear sky indicators
    private static final Pattern CLEAR_PATTERN = Pattern.compile(
            "\\b(CLR|SKC)\\b"
    );

    // Pattern for temperature/dewpoint: M prefix for negative, separated by /
    private static final Pattern TEMP_PATTERN = Pattern.compile(
            "\\s(M)?(\\d{2})/(M)?(\\d{2})\\s"
    );

    // Pattern for altimeter setting: A followed by 4 digits
    private static final Pattern ALTIMETER_PATTERN = Pattern.compile(
            "A(\\d{4})"
    );

    /**
     * Parses a raw METAR string into structured data.
     * Missing fields are left null. Never throws exceptions.
     *
     * @param rawMetar the raw METAR observation string
     * @return MetarData object with all extracted fields, or null if input is null/empty
     */
    public MetarData parse(String rawMetar) {
        if (rawMetar == null || rawMetar.trim().isEmpty()) {
            return null;
        }

        MetarData data = new MetarData();
        data.setRawMetar(rawMetar);

        // Parse each component independently, catching any exceptions
        try {
            parseIcaoCode(rawMetar, data);
        } catch (Exception e) {
            // Leave icaoCode null
        }

        try {
            parseTimestamp(rawMetar, data);
        } catch (Exception e) {
            // Leave timestamp null
        }

        try {
            parseWind(rawMetar, data);
        } catch (Exception e) {
            // Leave wind fields null
        }

        try {
            parseVisibility(rawMetar, data);
        } catch (Exception e) {
            // Leave visibility null
        }

        try {
            parseClouds(rawMetar, data);
        } catch (Exception e) {
            // Leave cloudLayers empty
        }

        try {
            parseTemperature(rawMetar, data);
        } catch (Exception e) {
            // Leave temp/dewpoint null
        }

        try {
            parseAltimeter(rawMetar, data);
        } catch (Exception e) {
            // Leave altimeter null
        }

        return data;
    }

    private void parseIcaoCode(String metar, MetarData data) {
        Matcher matcher = ICAO_PATTERN.matcher(metar);
        if (matcher.find()) {
            data.setIcaoCode(matcher.group(1));
        }
    }

    private void parseTimestamp(String metar, MetarData data) {
        Matcher matcher = TIMESTAMP_PATTERN.matcher(metar);
        if (matcher.find()) {
            data.setTimestamp(matcher.group(1));
        }
    }

    private void parseWind(String metar, MetarData data) {
        Matcher matcher = WIND_PATTERN.matcher(metar);
        if (matcher.find()) {
            String direction = matcher.group(1);
            String speed = matcher.group(2);
            String gust = matcher.group(3);

            // Parse speed
            int windSpeed = Integer.parseInt(speed);
            data.setWindSpeedKt(windSpeed);

            // Handle gust
            if (gust != null) {
                data.setGustSpeedKt(Integer.parseInt(gust));
            }

            // Handle direction
            if ("VRB".equals(direction)) {
                // Variable wind direction
                data.setWindDirection(null);
                data.setVariableWind(true);
            } else {
                int windDir = Integer.parseInt(direction);
                if (windDir == 0 && windSpeed == 0) {
                    // Calm wind
                    data.setCalm(true);
                    data.setWindDirection(null);
                } else {
                    data.setWindDirection(windDir);
                }
            }
        }
    }

    private void parseVisibility(String metar, MetarData data) {
        Matcher matcher = VISIBILITY_PATTERN.matcher(metar);
        if (matcher.find()) {
            String integerPart = matcher.group("integer");
            String wholePart = matcher.group("whole");
            String numerator = matcher.group("num");
            String denominator = matcher.group("den");

            double visibility = 0.0;

            if (integerPart != null) {
                // Simple case: "10SM" or "3SM"
                visibility = Double.parseDouble(integerPart);
            } else if (numerator != null && denominator != null) {
                // Fractional: "1/2SM" or "1 1/2SM"
                double fraction = Double.parseDouble(numerator) / Double.parseDouble(denominator);
                if (wholePart != null) {
                    // Mixed: "1 1/2SM"
                    visibility = Double.parseDouble(wholePart) + fraction;
                } else {
                    // Pure fraction: "1/2SM"
                    visibility = fraction;
                }
            }

            data.setVisibilitySm(visibility);
        }
    }

    private void parseClouds(String metar, MetarData data) {
        // Check for clear sky first
        Matcher clearMatcher = CLEAR_PATTERN.matcher(metar);
        if (clearMatcher.find()) {
            data.setClearSky(true);
            return; // No cloud layers to parse
        }

        // Parse cloud layers
        Matcher matcher = CLOUD_PATTERN.matcher(metar);
        while (matcher.find()) {
            String coverage = matcher.group(1);
            String altitudeStr = matcher.group(2);
            String significantCloud = matcher.group(3); // CB or TCU

            // Altitude is in hundreds of feet
            int altitudeFt = Integer.parseInt(altitudeStr) * 100;

            CloudLayer layer = new CloudLayer(coverage, altitudeFt, significantCloud);
            data.addCloudLayer(layer);
        }
    }

    private void parseTemperature(String metar, MetarData data) {
        Matcher matcher = TEMP_PATTERN.matcher(metar);
        if (matcher.find()) {
            String tempSign = matcher.group(1);
            String tempValue = matcher.group(2);
            String dewpSign = matcher.group(3);
            String dewpValue = matcher.group(4);

            // Parse temperature
            int temp = Integer.parseInt(tempValue);
            if ("M".equals(tempSign)) {
                temp = -temp;
            }
            data.setTempC(temp);

            // Parse dewpoint
            int dewp = Integer.parseInt(dewpValue);
            if ("M".equals(dewpSign)) {
                dewp = -dewp;
            }
            data.setDewpointC(dewp);
        }
    }

    private void parseAltimeter(String metar, MetarData data) {
        Matcher matcher = ALTIMETER_PATTERN.matcher(metar);
        if (matcher.find()) {
            String altStr = matcher.group(1);
            // Convert "3009" to 30.09 inHg
            double altimeter = Double.parseDouble(altStr.substring(0, 2) + "." + altStr.substring(2));
            data.setAltimeterInHg(altimeter);
        }
    }
}
