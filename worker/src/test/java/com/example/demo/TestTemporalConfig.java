package com.example.demo;

import io.temporal.client.WorkflowClient;
import io.temporal.serviceclient.WorkflowServiceStubs;
import io.temporal.testing.TestWorkflowEnvironment;
import io.temporal.worker.Worker;
import io.temporal.worker.WorkerFactory;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

@TestConfiguration
public class TestTemporalConfig {

    @Bean
    @Primary
    public TestWorkflowEnvironment testWorkflowEnvironment() {
        return TestWorkflowEnvironment.newInstance();
    }

    @Bean
    @Primary
    public WorkflowClient workflowClient(TestWorkflowEnvironment testEnv) {
        return testEnv.getWorkflowClient();
    }

    @Bean
    @Primary
    public WorkflowServiceStubs workflowServiceStubs(TestWorkflowEnvironment testEnv) {
        return testEnv.getWorkflowServiceStubs();
    }

    @Bean
    @Primary
    public WorkerFactory workerFactory(TestWorkflowEnvironment testEnv) {
        return testEnv.getWorkerFactory();
    }

    @Bean
    @Primary
    public Worker worker(WorkerFactory workerFactory) {
        return workerFactory.newWorker("default-task-queue");
    }
}
