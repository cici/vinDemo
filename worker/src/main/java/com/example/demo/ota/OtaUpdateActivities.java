package com.example.demo.ota;

import io.temporal.activity.ActivityInterface;
import io.temporal.activity.ActivityMethod;

/**
 * Activities for OTA software updates.
 */
@ActivityInterface
public interface OtaUpdateActivities {

    /**
     * Sends a software update to the specified vehicle.
     *
     * @param tokenizedVin The tokenized VIN of the vehicle to update
     * @return The result of the OTA update operation
     */
    @ActivityMethod
    OtaUpdateResult sendSoftwareUpdate(String tokenizedVin);
}
