package com.migros.couriertracking.controller;

import com.migros.couriertracking.dto.BatchLocationRequest;
import com.migros.couriertracking.dto.LocationRequest;
import com.migros.couriertracking.service.LocationIngestionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Ingestion endpoints for streamed courier locations.
 */
@RestController
@RequestMapping("/api/v1/locations")
@RequiredArgsConstructor
@Tag(name = "Locations", description = "Ingest streamed courier geolocations")
public class LocationController {

    private final LocationIngestionService ingestionService;

    @Operation(summary = "Ingest a single courier location ping")
    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void ingest(@Valid @RequestBody LocationRequest request) {
        ingestionService.ingest(request.toDomain());
    }

    @Operation(summary = "Ingest a batch of courier location pings")
    @PostMapping("/batch")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void ingestBatch(@Valid @RequestBody BatchLocationRequest request) {
        ingestionService.ingestBatch(
                request.locations().stream().map(LocationRequest::toDomain).toList());
    }
}
