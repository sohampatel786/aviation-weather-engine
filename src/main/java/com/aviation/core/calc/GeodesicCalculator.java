package com.aviation.core.calc;

/**
 * Calculates spherical geodesic distance (Haversine formula) and true bearing
 * between geographic coordinates.
 *
 * Used for:
 * - Calculating distance between flight waypoints in Nautical Miles (NM)
 * - Finding nearest emergency diversion alternate airports
 * - Computing initial flight track / bearing angles
 */
public class GeodesicCalculator {

    // Earth's mean radius in Nautical Miles (1 NM = 1.852 km)
    private static final double EARTH_RADIUS_NM = 3440.065;

    /**
     * Calculates great-circle distance between two lat/lon coordinates in Nautical Miles.
     *
     * @param lat1 Origin latitude in decimal degrees
     * @param lon1 Origin longitude in decimal degrees
     * @param lat2 Destination latitude in decimal degrees
     * @param lon2 Destination longitude in decimal degrees
     * @return Distance in Nautical Miles (rounded to 1 decimal place)
     */
    public static double calculateDistanceNm(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double phi1 = Math.toRadians(lat1);
        double phi2 = Math.toRadians(lat2);

        // Haversine formula
        double a = Math.sin(dLat / 2.0) * Math.sin(dLat / 2.0) +
                   Math.cos(phi1) * Math.cos(phi2) *
                   Math.sin(dLon / 2.0) * Math.sin(dLon / 2.0);

        double c = 2.0 * Math.atan2(Math.sqrt(a), Math.sqrt(1.0 - a));
        double distance = EARTH_RADIUS_NM * c;

        return Math.round(distance * 10.0) / 10.0;
    }

    /**
     * Calculates the initial forward bearing (track) in degrees (000° to 360°)
     * from coordinate 1 to coordinate 2.
     */
    public static int calculateBearing(double lat1, double lon1, double lat2, double lon2) {
        double phi1 = Math.toRadians(lat1);
        double phi2 = Math.toRadians(lat2);
        double deltaLambda = Math.toRadians(lon2 - lon1);

        double y = Math.sin(deltaLambda) * Math.cos(phi2);
        double x = Math.cos(phi1) * Math.sin(phi2) -
                   Math.sin(phi1) * Math.cos(phi2) * Math.cos(deltaLambda);

        double theta = Math.atan2(y, x);
        double bearing = (Math.toDegrees(theta) + 360.0) % 360.0;

        return (int) Math.round(bearing);
    }
}
