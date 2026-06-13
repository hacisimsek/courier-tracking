package com.migros.couriertracking.domain;

/**
 * Immutable geographic coordinate (WGS-84).
 *
 * @param lat latitude in decimal degrees
 * @param lng longitude in decimal degrees
 */
public record GeoPoint(double lat, double lng) {
}
