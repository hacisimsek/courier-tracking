package com.migros.couriertracking.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/**
 * Wrapper enabling element-level validation of a batch of location pings.
 *
 * @param locations the pings to ingest (each individually validated)
 */
public record BatchLocationRequest(
        @NotEmpty(message = "locations must not be empty")
        @Valid
        List<LocationRequest> locations
) {
}
