package com.migros.couriertracking.repository.inmemory;

import com.migros.couriertracking.domain.GeoPoint;
import com.migros.couriertracking.domain.Store;
import com.migros.couriertracking.domain.StoreEntrance;
import com.migros.couriertracking.repository.StoreEntranceRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * In-memory entrance log with atomic re-entry suppression.
 *
 * <p>For each {@code (courier, store)} pair the timestamp of the last in-radius
 * sighting is tracked. A ping counts as a new entrance only when the pair has
 * not been seen before, or the gap since the last sighting exceeds the re-entry
 * window. The presence timestamp is refreshed on every in-radius ping, so a
 * courier that lingers inside (or jitters across the boundary) is logged only
 * once, while a genuine return after being away is logged again.</p>
 *
 * <p>The decision and the log append happen inside a single
 * {@link ConcurrentHashMap#compute} on the per-pair key, making the whole
 * register-or-suppress operation atomic without a global lock.</p>
 */
@Repository
public class InMemoryStoreEntranceRepository implements StoreEntranceRepository {

    /** key {@code courierId::storeId} -> epoch millis of last in-radius sighting. */
    private final Map<String, Long> lastSeenMillis = new ConcurrentHashMap<>();

    /** courierId -> ordered list of logged entrances. */
    private final Map<String, List<StoreEntrance>> entrancesByCourier = new ConcurrentHashMap<>();

    @Override
    public Optional<StoreEntrance> registerEntrance(String courierId,
                                                    Store store,
                                                    Instant time,
                                                    GeoPoint point,
                                                    long reentryWindowSeconds) {
        String key = courierId + "::" + store.id();
        long now = time.toEpochMilli();
        long windowMillis = reentryWindowSeconds * 1000L;
        StoreEntrance[] registered = new StoreEntrance[1];

        lastSeenMillis.compute(key, (k, lastSeen) -> {
            boolean newEntrance = (lastSeen == null) || (now - lastSeen > windowMillis);
            if (newEntrance) {
                StoreEntrance entrance =
                        new StoreEntrance(courierId, store.id(), store.name(), time, point);
                entrancesByCourier
                        .computeIfAbsent(courierId, c -> new CopyOnWriteArrayList<>())
                        .add(entrance);
                registered[0] = entrance;
            }
            // Refresh presence; guard against out-of-order pings moving it backwards.
            return lastSeen == null ? now : Math.max(lastSeen, now);
        });

        return Optional.ofNullable(registered[0]);
    }

    @Override
    public List<StoreEntrance> findByCourierId(String courierId) {
        return List.copyOf(entrancesByCourier.getOrDefault(courierId, List.of()));
    }
}
