package com.example.demo.ota;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;

/**
 * Test implementation of OTA update activities with minimal delays.
 * Uses short delays (100ms) instead of production delays (15 seconds) for faster test execution.
 */
public class TestOtaUpdateActivitiesImpl implements OtaUpdateActivities {

    private static final Logger logger = LoggerFactory.getLogger(TestOtaUpdateActivitiesImpl.class);
    private static final double SUCCESS_RATE = 0.9; // 90% success rate
    private static final long TEST_SLEEP_DURATION_MS = 100; // 100ms for tests

    @Override
    public OtaUpdateResult sendSoftwareUpdate(String tokenizedVin) {
        logger.info("(TEST) Starting OTA update for tokenized VIN: {}", tokenizedVin);

        try {
            // Short delay for testing
            Thread.sleep(TEST_SLEEP_DURATION_MS);

            // Generate random success/failure (90% success rate)
            boolean success = Math.random() > (1 - SUCCESS_RATE);
            String status = success ? OtaUpdateResult.STATUS_SUCCESS : OtaUpdateResult.STATUS_FAILED;

            logger.info("(TEST) OTA update completed for tokenized VIN: {} with status: {}", tokenizedVin, status);

            return new OtaUpdateResult(
                tokenizedVin,
                status,
                Instant.now()
            );

        } catch (InterruptedException e) {
            logger.error("(TEST) OTA update interrupted for tokenized VIN: {}", tokenizedVin, e);
            Thread.currentThread().interrupt();
            return new OtaUpdateResult(
                tokenizedVin,
                OtaUpdateResult.STATUS_FAILED,
                Instant.now()
            );
        }
    }
}
