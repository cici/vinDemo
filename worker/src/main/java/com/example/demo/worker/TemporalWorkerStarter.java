package com.example.demo.worker;

import com.example.demo.activity.GreetingActivity;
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

    public TemporalWorkerStarter(WorkerFactory workerFactory, Worker worker, GreetingActivity greetingActivity) {
        this.workerFactory = workerFactory;
        this.worker = worker;
        this.greetingActivity = greetingActivity;
    }

    @Override
    public void run(String... args) {
        // Register workflow implementations
        worker.registerWorkflowImplementationTypes(GreetingWorkflowImpl.class);
        
        // Register activity implementations
        worker.registerActivitiesImplementations(greetingActivity);
        
        // Start the worker
        workerFactory.start();
        
        System.out.println("Temporal worker started successfully!");
    }
}
