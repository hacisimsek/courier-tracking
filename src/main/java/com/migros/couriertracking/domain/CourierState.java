package com.migros.couriertracking.domain;

/**
 * Immutable accumulated travel state for a single courier.
 *
 * <p>Kept immutable on purpose: it is swapped atomically inside a
 * {@link java.util.concurrent.ConcurrentHashMap#compute} call, so distance
 * accumulation stays consistent under concurrent pings for the same courier
 * without a global lock.</p>
 *
 * @param lastPoint            most recent known position
 * @param totalDistanceMeters  running sum of consecutive segment distances
 */
public record CourierState(GeoPoint lastPoint, double totalDistanceMeters) {

    public static CourierState first(GeoPoint point) {
        return new CourierState(point, 0.0);
    }

    public CourierState advancedTo(GeoPoint next, double segmentMeters) {
        return new CourierState(next, totalDistanceMeters + segmentMeters);
    }
}
