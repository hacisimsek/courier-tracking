package com.migros.couriertracking.repository.inmemory;

import com.migros.couriertracking.domain.Store;
import com.migros.couriertracking.repository.StoreRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * In-memory store catalog. Populated once at startup by the store loader and
 * read-only thereafter.
 */
@Repository
public class InMemoryStoreRepository implements StoreRepository {

    private final List<Store> stores = new CopyOnWriteArrayList<>();

    /** Replaces the catalog with the given stores (called at startup). */
    public void replaceAll(List<Store> loaded) {
        stores.clear();
        stores.addAll(loaded);
    }

    @Override
    public List<Store> findAll() {
        return List.copyOf(stores);
    }
}
