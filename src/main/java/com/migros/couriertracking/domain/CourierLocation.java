package com.migros.couriertracking.domain;

import java.time.Instant;

/**
 * A single streamed geolocation ping from a courier.
 *
 * @param courierId originating courier
 * @param timestamp moment the position was recorded
 * @param point     coordinates at that moment
 */
public record CourierLocation(String courierId, Instant timestamp, GeoPoint point) {
}
