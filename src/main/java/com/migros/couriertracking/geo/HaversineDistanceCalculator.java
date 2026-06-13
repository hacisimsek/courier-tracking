package com.migros.couriertracking.geo;

import com.migros.couriertracking.domain.GeoPoint;
import org.springframework.stereotype.Component;

/**
 * Haversine implementation of {@link DistanceCalculator}.
 *
 * <p>Computes the great-circle distance assuming a spherical Earth. Accuracy is
 * well within a meter at city scale, which is more than sufficient for a 100m
 * geofence and aggregate travel distances.</p>
 */
@Component
public class HaversineDistanceCalculator implements DistanceCalculator {

    /** Mean Earth radius in meters (IUGG). */
    private static final double EARTH_RADIUS_METERS = 6_371_000.0;

    @Override
    public double distanceMeters(GeoPoint a, GeoPoint b) {
        double lat1 = Math.toRadians(a.lat());
        double lat2 = Math.toRadians(b.lat());
        double dLat = Math.toRadians(b.lat() - a.lat());
        double dLng = Math.toRadians(b.lng() - a.lng());

        double sinDLat = Math.sin(dLat / 2);
        double sinDLng = Math.sin(dLng / 2);

        double h = sinDLat * sinDLat
                + Math.cos(lat1) * Math.cos(lat2) * sinDLng * sinDLng;

        double c = 2 * Math.atan2(Math.sqrt(h), Math.sqrt(1 - h));
        return EARTH_RADIUS_METERS * c;
    }
}
