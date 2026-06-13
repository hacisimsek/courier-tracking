package com.migros.couriertracking.dto;

/**
 * Response for a total-travel-distance query.
 *
 * @param courierId           the queried courier
 * @param totalDistanceMeters total distance travelled, in meters
 */
public record TotalDistanceResponse(String courierId, double totalDistanceMeters) {
}
