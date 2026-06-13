package com.migros.couriertracking.dto;

import com.migros.couriertracking.domain.Store;

/**
 * Response describing a store in the catalog.
 */
public record StoreResponse(String id, String name, double lat, double lng) {

    public static StoreResponse from(Store store) {
        return new StoreResponse(
                store.id(),
                store.name(),
                store.location().lat(),
                store.location().lng()
        );
    }
}
