package com.example.demo.worker;

import com.example.demo.activity.GreetingActivity;
import com.example.demo.ota.OtaUpdateActivities;
import com.example.demo.ota.OtaUpdateWorkflowImpl;
import com.example.demo.workflow.GreetingWorkflowImpl;
import io.temporal.worker.Worker;
import io.temporal.worker.WorkerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!test")
public class TemporalWorkerStarter implements CommandLineRunner {

    private final WorkerFactory workerFactory;
    private final Worker worker;
    private final GreetingActivity greetingActivity;
    private final OtaUpdateActivities otaUpdateActivities;

    public TemporalWorkerStarter(
        WorkerFactory workerFactory,
        Worker worker,
        GreetingActivity greetingActivity,
        OtaUpdateActivities otaUpdateActivities
    ) {
        this.workerFactory = workerFactory;
        this.worker = worker;
        this.greetingActivity = greetingActivity;
        this.otaUpdateActivities = otaUpdateActivities;
    }

    @Override
    public void run(String... args) {
        // Register workflow implementations
        worker.registerWorkflowImplementationTypes(
            GreetingWorkflowImpl.class,
            OtaUpdateWorkflowImpl.class
        );

        // Register activity implementations
        worker.registerActivitiesImplementations(greetingActivity, otaUpdateActivities);

        // Start the worker
        workerFactory.start();

        System.out.println("Temporal worker started successfully!");
    }
}
