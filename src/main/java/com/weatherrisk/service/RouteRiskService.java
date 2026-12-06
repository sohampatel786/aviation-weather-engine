package com.weatherrisk.service;

import com.aviation.core.calc.AeronauticalPhysicsCalculator;
import com.aviation.core.calc.GeodesicCalculator;
import com.weatherrisk.dto.*;
import com.weatherrisk.entity.AircraftProfile;
import com.weatherrisk.entity.Airport;
import com.weatherrisk.entity.enums.CrosswindRiskStatus;
import com.weatherrisk.entity.enums.RunwaySufficiencyStatus;
import com.weatherrisk.repository.AircraftProfileRepository;
import com.weatherrisk.repository.AirportRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Service for multi-airport flight planning route risk assessment.
 * Evaluates each airport in the route sequence, aggregates risk ratings,
 * and computes aerodynamic navigation, winds aloft, fuel burn, and vertical flight profiles.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RouteRiskService {

    private final WeatherRiskService weatherRiskService;
    private final AirportRepository airportRepository;
    private final AircraftProfileRepository aircraftProfileRepository;

    @Transactional
    public RouteRiskResponseDTO evaluateRoute(RouteRiskRequestDTO request) {
        if (request == null || request.getIcaoCodes() == null || request.getIcaoCodes().isEmpty()) {
            throw new IllegalArgumentException("Route must contain at least one airport ICAO code");
        }
        if (request.getAircraftProfileId() == null) {
            throw new IllegalArgumentException("Aircraft profile ID must be provided");
        }

        AircraftProfile aircraft = aircraftProfileRepository.findById(request.getAircraftProfileId())
                .orElse(null);

        List<RiskEvaluationResponseDTO> legEvaluations = new ArrayList<>();
        List<Airport> routeAirports = new ArrayList<>();

        for (String icao : request.getIcaoCodes()) {
            String cleanIcao = icao.trim().toUpperCase();
            RiskEvaluationRequestDTO legReq = RiskEvaluationRequestDTO.builder()
                    .icaoCode(cleanIcao)
                    .aircraftProfileId(request.getAircraftProfileId())
                    .build();
            RiskEvaluationResponseDTO eval = weatherRiskService.evaluateRisk(legReq);
            legEvaluations.add(eval);

            airportRepository.findByIcaoCode(cleanIcao).ifPresentOrElse(
                    routeAirports::add,
                    () -> routeAirports.add(Airport.builder()
                            .icaoCode(cleanIcao)
                            .name(eval.getAirportName())
                            .elevationFt(0.0)
                            .latitude(28.5)
                            .longitude(77.1)
                            .build())
            );
        }

        String aircraftName = aircraft != null ? aircraft.getName() :
                (!legEvaluations.isEmpty() ? legEvaluations.get(0).getAircraftName() : "Unknown");

        String overallRisk = calculateOverallRisk(legEvaluations);
        String summary = generateRouteSummary(legEvaluations, overallRisk);

        RoutePerformanceDTO performance = calculateRoutePerformance(routeAirports, legEvaluations, aircraft);

        return RouteRiskResponseDTO.builder()
                .aircraftName(aircraftName)
                .legEvaluations(legEvaluations)
                .overallRiskLevel(overallRisk)
                .routeSummary(summary)
                .performance(performance)
                .build();
    }

    private RoutePerformanceDTO calculateRoutePerformance(
            List<Airport> airports,
            List<RiskEvaluationResponseDTO> evaluations,
            AircraftProfile aircraft
    ) {
        if (airports == null || airports.size() < 2) {
            return null;
        }

        double cruiseCas = aircraft != null ? aircraft.getEffectiveCruiseSpeedKt() : 450.0;
        double cruiseAlt = aircraft != null ? aircraft.getEffectiveCruiseAltitudeFt() : 34000.0;
        double fuelFlow = aircraft != null ? aircraft.getEffectiveFuelFlowKgPerHour() : 2400.0;
        double climbRate = aircraft != null ? aircraft.getEffectiveClimbRateFpm() : 2200.0;
        double descentRate = aircraft != null ? aircraft.getEffectiveDescentRateFpm() : 1800.0;
        boolean isJet = aircraft != null ? aircraft.isJetAircraft() : true;

        double oatAtCruise = AeronauticalPhysicsCalculator.calculateISATemperature(cruiseAlt);
        double cruiseTas = AeronauticalPhysicsCalculator.calculateTrueAirspeed(cruiseCas, cruiseAlt, oatAtCruise);

        List<RouteLegPerformanceDTO> legPerformances = new ArrayList<>();
        List<VerticalProfileWaypointDTO> verticalProfile = new ArrayList<>();

        double cumulativeDistance = 0.0;
        double totalDistance = 0.0;
        double totalEteMinutes = 0.0;
        double totalTripFuelKg = 0.0;

        for (int i = 0; i < airports.size() - 1; i++) {
            Airport fromApt = airports.get(i);
            Airport toApt = airports.get(i + 1);
            RiskEvaluationResponseDTO fromEval = i < evaluations.size() ? evaluations.get(i) : null;
            RiskEvaluationResponseDTO toEval = (i + 1) < evaluations.size() ? evaluations.get(i + 1) : null;

            double lat1 = fromApt.getLatitude() != null ? fromApt.getLatitude() : 28.5;
            double lon1 = fromApt.getLongitude() != null ? fromApt.getLongitude() : 77.1;
            double lat2 = toApt.getLatitude() != null ? toApt.getLatitude() : 19.0;
            double lon2 = toApt.getLongitude() != null ? toApt.getLongitude() : 72.8;

            double distNm = GeodesicCalculator.calculateDistanceNm(lat1, lon1, lat2, lon2);
            if (distNm < 1.0) distNm = 150.0; // minimum plausible leg distance
            int trueTrack = GeodesicCalculator.calculateBearing(lat1, lon1, lat2, lon2);

            // Synthesize enroute winds from departure/destination weather readings
            int windDir = 270;
            int windSpd = 15;
            if (fromEval != null && fromEval.getWeather() != null) {
                try {
                    windDir = Integer.parseInt(fromEval.getWeather().getWindDirection().replaceAll("[^0-9]", ""));
                } catch (Exception ignored) {}
                if (fromEval.getWeather().getWindSpeedKt() != null) {
                    windSpd = fromEval.getWeather().getWindSpeedKt();
                }
            }

            AeronauticalPhysicsCalculator.LegNavigationResult nav =
                    AeronauticalPhysicsCalculator.calculateLegNavigation(distNm, trueTrack, cruiseTas, windDir, windSpd);

            double fromElev = fromApt.getElevationFt() != null ? fromApt.getElevationFt() : 0.0;
            double toElev = toApt.getElevationFt() != null ? toApt.getElevationFt() : 0.0;

            double fromTemp = (fromEval != null && fromEval.getWeather() != null && fromEval.getWeather().getTempC() != null)
                    ? fromEval.getWeather().getTempC() : 25.0;

            int freezingLvl = AeronauticalPhysicsCalculator.calculateFreezingLevel(fromElev, fromTemp);

            // Climb & Descent Top-of-Climb (TOC) and Top-of-Descent (TOD) calculations
            double climbAltDelta = Math.max(1000.0, cruiseAlt - fromElev);
            double climbTimeMin = climbAltDelta / climbRate;
            double tocDistNm = Math.min(distNm * 0.45, Math.round((climbTimeMin / 60.0) * (cruiseTas * 0.8) * 10.0) / 10.0);

            double descAltDelta = Math.max(1000.0, cruiseAlt - toElev);
            double descTimeMin = descAltDelta / descentRate;
            double todDistNm = Math.min(distNm * 0.45, Math.round((descTimeMin / 60.0) * (cruiseTas * 0.85) * 10.0) / 10.0);

            // Leg Fuel Burn
            double legFuelKg = Math.round((nav.eteMinutes() / 60.0) * fuelFlow * 10.0) / 10.0;

            // Icing Risk evaluation: visible moisture / cloud layers around freezing level
            String icingRisk = "NONE";
            if (freezingLvl > fromElev && freezingLvl < cruiseAlt) {
                boolean hasMoisture = false;
                if (fromEval != null && fromEval.getWeather() != null) {
                    WeatherReadingDTO w = fromEval.getWeather();
                    if (w.getRawMetar() != null && (w.getRawMetar().contains("OVC") || w.getRawMetar().contains("BKN") || w.getRawMetar().contains("RA") || w.getRawMetar().contains("SN"))) {
                        hasMoisture = true;
                    } else if (w.getTempC() != null && w.getDewpointC() != null && Math.abs(w.getTempC() - w.getDewpointC()) <= 3) {
                        hasMoisture = true;
                    }
                }
                icingRisk = hasMoisture ? "MODERATE" : "LIGHT";
            }

            RouteLegPerformanceDTO legPerf = RouteLegPerformanceDTO.builder()
                    .fromIcao(fromApt.getIcaoCode())
                    .toIcao(toApt.getIcaoCode())
                    .fromAirportName(fromApt.getName())
                    .toAirportName(toApt.getName())
                    .distanceNm(nav.distanceNm())
                    .trueTrackDeg(nav.trueTrackDeg())
                    .trueHeadingDeg(nav.trueHeadingDeg())
                    .driftAngleDeg(nav.driftAngleDeg())
                    .calibratedAirspeedKt(cruiseCas)
                    .trueAirspeedKt(nav.tasKt())
                    .windDirectionDeg(windDir)
                    .windSpeedKt(windSpd)
                    .headwindComponentKt(nav.headwindComponentKt())
                    .crosswindComponentKt(nav.crosswindComponentKt())
                    .groundspeedKt(nav.groundspeedKt())
                    .eteMinutes(nav.eteMinutes())
                    .eteFormatted(formatDuration(nav.eteMinutes()))
                    .legFuelBurnKg(legFuelKg)
                    .cruiseAltitudeFt(cruiseAlt)
                    .freezingLevelFt(freezingLvl)
                    .topOfClimbDistanceNm(tocDistNm)
                    .topOfDescentDistanceNm(todDistNm)
                    .fromElevationFt(fromElev)
                    .toElevationFt(toElev)
                    .icingRiskLevel(icingRisk)
                    .build();

            legPerformances.add(legPerf);

            // Build Vertical Profile Points for this leg
            if (i == 0) {
                // Departure point
                verticalProfile.add(VerticalProfileWaypointDTO.builder()
                        .label(fromApt.getIcaoCode() + " (DEP)")
                        .icaoCode(fromApt.getIcaoCode())
                        .cumulativeDistanceNm(0.0)
                        .altitudeFt(fromElev)
                        .terrainElevationFt(fromElev)
                        .freezingLevelFt(freezingLvl)
                        .outsideAirTempC(fromTemp)
                        .flightPhase("DEPARTURE")
                        .icingRisk(false)
                        .build());
            }

            // Top of Climb
            double tocCumDist = Math.round((cumulativeDistance + tocDistNm) * 10.0) / 10.0;
            verticalProfile.add(VerticalProfileWaypointDTO.builder()
                    .label("TOC (FL" + (int)(cruiseAlt / 100) + ")")
                    .icaoCode(fromApt.getIcaoCode() + "-TOC")
                    .cumulativeDistanceNm(tocCumDist)
                    .altitudeFt(cruiseAlt)
                    .terrainElevationFt(Math.min(fromElev, toElev) * 0.8)
                    .freezingLevelFt(freezingLvl)
                    .outsideAirTempC(oatAtCruise)
                    .flightPhase("CLIMB")
                    .icingRisk(icingRisk.equals("MODERATE") || icingRisk.equals("SEVERE"))
                    .build());

            // Midpoint Cruise Waypoint
            double midDist = Math.round((cumulativeDistance + (distNm / 2.0)) * 10.0) / 10.0;
            verticalProfile.add(VerticalProfileWaypointDTO.builder()
                    .label("CRZ (" + fromApt.getIcaoCode() + "→" + toApt.getIcaoCode() + ")")
                    .icaoCode("MID-" + (i + 1))
                    .cumulativeDistanceNm(midDist)
                    .altitudeFt(cruiseAlt)
                    .terrainElevationFt(Math.max(fromElev, toElev) * 0.5)
                    .freezingLevelFt(freezingLvl)
                    .outsideAirTempC(oatAtCruise)
                    .flightPhase("CRUISE")
                    .icingRisk(false)
                    .build());

            // Top of Descent
            double todCumDist = Math.round((cumulativeDistance + distNm - todDistNm) * 10.0) / 10.0;
            verticalProfile.add(VerticalProfileWaypointDTO.builder()
                    .label("TOD (DES)")
                    .icaoCode(toApt.getIcaoCode() + "-TOD")
                    .cumulativeDistanceNm(todCumDist)
                    .altitudeFt(cruiseAlt)
                    .terrainElevationFt(toElev * 0.9)
                    .freezingLevelFt(freezingLvl)
                    .outsideAirTempC(oatAtCruise)
                    .flightPhase("DESCENT")
                    .icingRisk(icingRisk.equals("MODERATE") || icingRisk.equals("SEVERE"))
                    .build());

            // Arrival point
            cumulativeDistance += distNm;
            double toTemp = (toEval != null && toEval.getWeather() != null && toEval.getWeather().getTempC() != null)
                    ? toEval.getWeather().getTempC() : 25.0;

            verticalProfile.add(VerticalProfileWaypointDTO.builder()
                    .label(toApt.getIcaoCode() + " (" + (i == airports.size() - 2 ? "DEST" : "INT") + ")")
                    .icaoCode(toApt.getIcaoCode())
                    .cumulativeDistanceNm(Math.round(cumulativeDistance * 10.0) / 10.0)
                    .altitudeFt(toElev)
                    .terrainElevationFt(toElev)
                    .freezingLevelFt(freezingLvl)
                    .outsideAirTempC(toTemp)
                    .flightPhase(i == airports.size() - 2 ? "ARRIVAL" : "INTERMEDIATE")
                    .icingRisk(false)
                    .build());

            totalDistance += distNm;
            totalEteMinutes += nav.eteMinutes();
            totalTripFuelKg += legFuelKg;
        }

        // Calculate whole flight fuel plan
        AeronauticalPhysicsCalculator.FuelCalculationResult fuelPlan =
                AeronauticalPhysicsCalculator.calculateFuelPlan(totalEteMinutes / 60.0, fuelFlow, airports.size() - 1, isJet);

        double avgGs = totalEteMinutes > 0 ? Math.round((totalDistance / (totalEteMinutes / 60.0)) * 10.0) / 10.0 : cruiseTas;

        return RoutePerformanceDTO.builder()
                .totalDistanceNm(Math.round(totalDistance * 10.0) / 10.0)
                .totalEteMinutes(Math.round(totalEteMinutes * 10.0) / 10.0)
                .totalFlightTimeFormatted(formatDuration(totalEteMinutes))
                .averageGroundspeedKt(avgGs)
                .cruiseAltitudeFt(cruiseAlt)
                .cruiseTrueAirspeedKt(cruiseTas)
                .taxiFuelKg(fuelPlan.taxiFuelKg())
                .climbFuelPenaltyKg(fuelPlan.climbFuelPenaltyKg())
                .tripCruiseFuelKg(fuelPlan.tripCruiseFuelKg())
                .contingencyFuelKg(fuelPlan.contingencyFuelKg())
                .alternateReserveFuelKg(fuelPlan.alternateReserveFuelKg())
                .totalRampFuelRequiredKg(fuelPlan.totalRampFuelRequiredKg())
                .fuelEnduranceHours(fuelPlan.fuelEnduranceHours())
                .fuelEnduranceFormatted(formatDuration(fuelPlan.fuelEnduranceHours() * 60.0))
                .legPerformances(legPerformances)
                .verticalProfile(verticalProfile)
                .build();
    }

    private String formatDuration(double minutes) {
        int totalMin = (int) Math.round(minutes);
        int hrs = totalMin / 60;
        int mins = totalMin % 60;
        if (hrs > 0) {
            return String.format("%dh %02dm", hrs, mins);
        } else {
            return String.format("%d min", mins);
        }
    }

    private String calculateOverallRisk(List<RiskEvaluationResponseDTO> legs) {
        // If ANY leg is DANGEROUS or INSUFFICIENT -> overall route is DANGEROUS
        boolean hasDangerous = legs.stream().anyMatch(l ->
                l.getCrosswindStatus() == CrosswindRiskStatus.DANGEROUS ||
                l.getRunwaySufficiencyStatus() == RunwaySufficiencyStatus.INSUFFICIENT);

        if (hasDangerous) {
            return "DANGEROUS";
        }

        // If ANY leg has CAUTION or UNCERTAIN -> overall route is CAUTION
        boolean hasCaution = legs.stream().anyMatch(l ->
                l.getCrosswindStatus() == CrosswindRiskStatus.CAUTION ||
                l.getCrosswindStatus() == CrosswindRiskStatus.UNCERTAIN);

        if (hasCaution) {
            return "CAUTION";
        }

        // All legs are SAFE / SUFFICIENT
        return "SAFE";
    }

    private String generateRouteSummary(List<RiskEvaluationResponseDTO> legs, String overallRisk) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Route risk evaluation for %d airport(s). Overall Route Status: %s. ",
                legs.size(), overallRisk));

        for (RiskEvaluationResponseDTO leg : legs) {
            sb.append(String.format("[%s: Crosswind %s (%.1f kt), Runway %s] ",
                    leg.getIcaoCode(),
                    leg.getCrosswindStatus(),
                    leg.getCrosswindKt() != null ? leg.getCrosswindKt() : 0.0,
                    leg.getRunwaySufficiencyStatus()));
        }

        return sb.toString().trim();
    }
}

