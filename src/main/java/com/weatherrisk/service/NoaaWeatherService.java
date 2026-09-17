package com.weatherrisk.service;

import com.aviation.core.model.MetarData;
import com.aviation.core.parser.MetarParser;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * NOAA Aviation Weather API Client.
 *
 * Fetches live METAR observations from the official NOAA Aviation Weather API:
 * https://aviationweather.gov/api/data/metar?ids={ICAO}&format=json
 *
 * NOAA POLICY REQUIREMENT:
 * All requests MUST include a custom User-Agent header identifying the application.
 * Without it, requests may be blocked. Format: "ApplicationName/Version (contact-info)"
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class NoaaWeatherService {

    private static final String NOAA_BASE_URL = "https://aviationweather.gov/api/data/metar";
    private static final String USER_AGENT = "AviationWeatherEngine/1.0 (academic-coursework; student@university.edu)";
    private static final Pattern RAWOB_PATTERN = Pattern.compile("\"rawOb\"\\s*:\\s*\"([^\"]+)\"");

    private final MetarParser metarParser;
    private final RestClient restClient = RestClient.builder()
            .baseUrl(NOAA_BASE_URL)
            .defaultHeader("User-Agent", USER_AGENT)
            .build();

    /**
     * Fetches live METAR string from NOAA and parses it via MetarParser.
     *
     * @param icaoCode 4-letter ICAO airport code (e.g., "KJFK", "KATL")
     * @return Parsed MetarData, or null if API call fails or no data for the ICAO
     */
    public MetarData fetchLiveMetar(String icaoCode) {
        if (icaoCode == null || icaoCode.trim().isEmpty()) {
            log.warn("Attempted to fetch METAR with null/empty ICAO code");
            return null;
        }

        String normalizedIcao = icaoCode.trim().toUpperCase();

        try {
            String jsonResponse = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .queryParam("ids", normalizedIcao)
                            .queryParam("format", "json")
                            .build())
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .body(String.class);

            if (jsonResponse == null || jsonResponse.trim().isEmpty() || jsonResponse.equals("[]")) {
                log.warn("NOAA API returned empty response for ICAO: {}", normalizedIcao);
                return null;
            }

            // Extract raw METAR observation string from rawOb field in JSON response
            String rawMetar = extractRawObservation(jsonResponse);
            if (rawMetar == null || rawMetar.trim().isEmpty()) {
                log.warn("Failed to extract rawOb from NOAA response for: {}", normalizedIcao);
                return null;
            }

            log.info("Successfully fetched live METAR for {}: {}", normalizedIcao, rawMetar);
            return metarParser.parse(rawMetar);

        } catch (Exception ex) {
            log.error("Error communicating with NOAA API for {}: {}", normalizedIcao, ex.getMessage());
            return null;
        }
    }

    /**
     * Extracts the rawOb field value from NOAA's JSON array response.
     * NOAA returns: [{"icaoId":"KATL","rawOb":"METAR KATL 021852Z ...", ...}]
     */
    private String extractRawObservation(String json) {
        Matcher matcher = RAWOB_PATTERN.matcher(json);
        if (matcher.find()) {
            // Handle escaped quotes in the JSON string
            return matcher.group(1).replace("\\\"", "\"");
        }
        return null;
    }
}