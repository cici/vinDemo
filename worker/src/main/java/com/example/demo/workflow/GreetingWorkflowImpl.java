package com.example.demo.workflow;

import com.example.demo.activity.GreetingActivity;
import io.temporal.activity.ActivityOptions;
import io.temporal.workflow.Workflow;

import java.time.Duration;

public class GreetingWorkflowImpl implements GreetingWorkflow {

    private final GreetingActivity activities = 
        Workflow.newActivityStub(
            GreetingActivity.class,
            ActivityOptions.newBuilder()
                .setStartToCloseTimeout(Duration.ofSeconds(10))
                .build()
        );

    @Override
    public String getGreeting(String name) {
        String greeting = activities.composeGreeting("Hello", name);
        return greeting;
    }
}
