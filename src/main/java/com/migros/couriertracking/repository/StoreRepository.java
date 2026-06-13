package com.migros.couriertracking.repository;

import com.migros.couriertracking.domain.Store;

import java.util.List;

/**
 * Read access to the loaded Migros store catalog.
 *
 * <p>Design pattern: <b>Repository</b>. The storage mechanism is hidden behind
 * this interface, so the in-memory implementation can later be replaced by a
 * database (e.g. Postgres/PostGIS) without changing callers.</p>
 */
public interface StoreRepository {

    /** @return all known stores. */
    List<Store> findAll();
}
