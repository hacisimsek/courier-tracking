package com.migros.couriertracking.domain;

/**
 * A Migros store location loaded from {@code stores.json}.
 *
 * @param id       stable identifier derived from the store name
 * @param name     human-readable store name
 * @param location store coordinates
 */
public record Store(String id, String name, GeoPoint location) {
}
