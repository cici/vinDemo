package com.example.demo.ota;

import io.temporal.workflow.WorkflowInterface;
import io.temporal.workflow.WorkflowMethod;

/**
 * Workflow interface for OTA software updates.
 */
@WorkflowInterface
public interface OtaUpdateWorkflow {

    /**
     * Executes an OTA update for the specified vehicle.
     *
     * @param tokenizedVin The tokenized VIN of the vehicle to update
     * @return The result of the OTA update operation
     */
    @WorkflowMethod
    OtaUpdateResult executeUpdate(String tokenizedVin);
}
