package com.example.demo.ota;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;

/**
 * Implementation of OTA update activities.
 * Simulates sending software updates to vehicles via HTTPS.
 */
@Component
public class OtaUpdateActivitiesImpl implements OtaUpdateActivities {

    private static final Logger logger = LoggerFactory.getLogger(OtaUpdateActivitiesImpl.class);
    private static final double SUCCESS_RATE = 0.9; // 90% success rate

    @Override
    public OtaUpdateResult sendSoftwareUpdate(String tokenizedVin) {
        logger.info("Starting OTA update for tokenized VIN: {}", tokenizedVin);

        try {
            // Simulate HTTPS call with 2-minute delay
            long sleepDuration = Duration.ofMinutes(1).toMillis();
            logger.info("Simulating HTTPS call (sleeping for {} ms)", sleepDuration);
            Thread.sleep(sleepDuration);

            // Generate random success/failure (90% success rate)
            boolean success = Math.random() > (1 - SUCCESS_RATE);
            String status = success ? OtaUpdateResult.STATUS_SUCCESS : OtaUpdateResult.STATUS_FAILED;

            logger.info("OTA update completed for tokenized VIN: {} with status: {}", tokenizedVin, status);

            return new OtaUpdateResult(
                tokenizedVin,
                status,
                Instant.now()
            );

        } catch (InterruptedException e) {
            logger.error("OTA update interrupted for tokenized VIN: {}", tokenizedVin, e);
            Thread.currentThread().interrupt();
            return new OtaUpdateResult(
                tokenizedVin,
                OtaUpdateResult.STATUS_FAILED,
                Instant.now()
            );
        }
    }
}
