package com.migros.couriertracking.event;

import com.migros.couriertracking.config.GeofenceProperties;
import com.migros.couriertracking.domain.CourierLocation;
import com.migros.couriertracking.domain.Store;
import com.migros.couriertracking.domain.StoreEntrance;
import com.migros.couriertracking.geo.DistanceCalculator;
import com.migros.couriertracking.repository.StoreEntranceRepository;
import com.migros.couriertracking.repository.StoreRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Observer that detects when a courier enters a store's geofence.
 *
 * <p>For each ping it checks every store; if the courier is within the
 * configured radius it asks the repository to register an entrance. The
 * repository enforces the re-entry suppression window, so this listener only
 * logs the events it is told are genuinely new.</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class StoreEntranceListener {

    private final StoreRepository storeRepository;
    private final StoreEntranceRepository entranceRepository;
    private final DistanceCalculator distanceCalculator;
    private final GeofenceProperties properties;

    @EventListener
    public void onLocationReceived(LocationReceivedEvent event) {
        CourierLocation location = event.location();
        double radius = properties.radiusMeters();

        for (Store store : storeRepository.findAll()) {
            double distance = distanceCalculator.distanceMeters(location.point(), store.location());
            if (distance <= radius) {
                entranceRepository.registerEntrance(
                        location.courierId(),
                        store,
                        location.timestamp(),
                        location.point(),
                        properties.reentryWindowSeconds()
                ).ifPresent(this::logEntrance);
            }
        }
    }

    private void logEntrance(StoreEntrance entrance) {
        log.info("Courier {} entered store '{}' at {}",
                entrance.courierId(), entrance.storeName(), entrance.entranceTime());
    }
}
