package com.migros.couriertracking.geo;

import com.migros.couriertracking.domain.GeoPoint;

/**
 * Strategy for computing the great-circle distance between two points.
 *
 * <p>Design pattern: <b>Strategy</b>. The distance algorithm is pluggable, so
 * Haversine can be swapped for Vincenty or an equirectangular approximation
 * without touching the callers (entrance detection and distance accumulation).</p>
 */
public interface DistanceCalculator {

    /**
     * @return distance between {@code a} and {@code b} in meters.
     */
    double distanceMeters(GeoPoint a, GeoPoint b);
}
