package com.migros.couriertracking.controller;

import com.migros.couriertracking.dto.TotalDistanceResponse;
import com.migros.couriertracking.service.TravelDistanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Query endpoints for courier travel distance.
 */
@RestController
@RequestMapping("/api/v1/couriers")
@RequiredArgsConstructor
@Tag(name = "Couriers", description = "Query courier travel distance")
public class CourierController {

    private final TravelDistanceService travelDistanceService;

    @Operation(summary = "Total distance travelled by a courier (meters)")
    @GetMapping("/{courierId}/total-distance")
    public TotalDistanceResponse getTotalDistance(@PathVariable String courierId) {
        Double distance = travelDistanceService.getTotalTravelDistance(courierId);
        return new TotalDistanceResponse(courierId, distance);
    }
}
