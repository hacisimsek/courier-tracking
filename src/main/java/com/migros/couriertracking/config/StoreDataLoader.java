package com.migros.couriertracking.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.migros.couriertracking.domain.GeoPoint;
import com.migros.couriertracking.domain.Store;
import com.migros.couriertracking.repository.inmemory.InMemoryStoreRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;

/**
 * Loads the store catalog from {@code stores.json} into the repository at
 * startup. A stable id is derived from each store name (slug) so entrances can
 * be keyed without relying on coordinate equality.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class StoreDataLoader implements ApplicationRunner {

    private final GeofenceProperties properties;
    private final ResourceLoader resourceLoader;
    private final ObjectMapper objectMapper;
    private final InMemoryStoreRepository storeRepository;

    /** Raw shape of an entry in stores.json. */
    private record StoreJson(String name, double lat, double lng) {
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        Resource resource = resourceLoader.getResource(properties.storesResource());
        try (InputStream in = resource.getInputStream()) {
            List<StoreJson> raw = objectMapper.readValue(in, new com.fasterxml.jackson.core.type.TypeReference<>() {
            });
            List<Store> stores = raw.stream()
                    .map(s -> new Store(slug(s.name()), s.name(), new GeoPoint(s.lat(), s.lng())))
                    .toList();
            storeRepository.replaceAll(stores);
            log.info("Loaded {} stores from {}", stores.size(), properties.storesResource());
        }
    }

    /** Produces a URL/key-safe identifier from a store name. */
    static String slug(String name) {
        String normalized = Normalizer.normalize(name, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return normalized.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("(^-|-$)", "");
    }
}
