package com.migros.couriertracking;

import com.migros.couriertracking.domain.CourierLocation;
import com.migros.couriertracking.domain.GeoPoint;
import com.migros.couriertracking.service.LocationIngestionService;
import com.migros.couriertracking.service.TravelDistanceService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifies that concurrent ingestion does not corrupt per-courier accumulated
 * distance. Each courier receives exactly two points (one segment), so the
 * expected total is order-independent; we fan all pings across a thread pool
 * and assert every courier's total is the single-segment distance.
 */
@SpringBootTest
class ConcurrencyIntegrationTest {

    @Autowired
    private LocationIngestionService ingestionService;

    @Autowired
    private TravelDistanceService travelDistanceService;

    @Test
    void concurrentPingsKeepPerCourierDistanceConsistent() throws Exception {
        int courierCount = 300;
        GeoPoint start = new GeoPoint(0, 0);
        GeoPoint end = new GeoPoint(0, 0.001); // ~111.2 m east

        List<Runnable> tasks = new ArrayList<>();
        for (int i = 0; i < courierCount; i++) {
            String courierId = "courier-" + i;
            tasks.add(() -> ingestionService.ingest(
                    new CourierLocation(courierId, Instant.now(), start)));
            tasks.add(() -> ingestionService.ingest(
                    new CourierLocation(courierId, Instant.now(), end)));
        }

        ExecutorService pool = Executors.newFixedThreadPool(32);
        CountDownLatch ready = new CountDownLatch(tasks.size());
        CountDownLatch go = new CountDownLatch(1);
        for (Runnable task : tasks) {
            pool.submit(() -> {
                ready.countDown();
                try {
                    go.await();
                    task.run();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }
        ready.await(10, TimeUnit.SECONDS);
        go.countDown(); // release all tasks roughly simultaneously
        pool.shutdown();
        assertThat(pool.awaitTermination(30, TimeUnit.SECONDS)).isTrue();

        for (int i = 0; i < courierCount; i++) {
            assertThat(travelDistanceService.getTotalTravelDistance("courier-" + i))
                    .as("courier-%d total distance", i)
                    .isCloseTo(111.2, org.assertj.core.data.Offset.offset(1.0));
        }
    }
}
