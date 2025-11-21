package com.example.demo.ota;

import java.time.Instant;

/**
 * Result of an OTA update operation.
 *
 * @param tokenizedVin The tokenized VIN that received the update
 * @param status The status of the update (SUCCESS or FAILED)
 * @param completedAt Timestamp when the update completed
 */
public record OtaUpdateResult(
    String tokenizedVin,
    String status,
    Instant completedAt
) {
    public static final String STATUS_SUCCESS = "SUCCESS";
    public static final String STATUS_FAILED = "FAILED";
}
