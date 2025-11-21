package com.example.demo.ota;

import io.temporal.activity.ActivityOptions;
import io.temporal.workflow.Workflow;

import java.time.Duration;

/**
 * Implementation of the OTA update workflow.
 */
public class OtaUpdateWorkflowImpl implements OtaUpdateWorkflow {

    private final OtaUpdateActivities activities;

    public OtaUpdateWorkflowImpl() {
        // Create activity stub with 5-minute timeout
        this.activities = Workflow.newActivityStub(
            OtaUpdateActivities.class,
            ActivityOptions.newBuilder()
                .setStartToCloseTimeout(Duration.ofMinutes(5))
                .build()
        );
    }

    @Override
    public OtaUpdateResult executeUpdate(String tokenizedVin) {
        // Call activity to send software update
        return activities.sendSoftwareUpdate(tokenizedVin);
    }
}
