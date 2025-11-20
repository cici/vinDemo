package com.example.demo.controller;

import com.example.demo.workflow.GreetingWorkflow;
import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/workflow")
public class WorkflowController {

    private final WorkflowClient workflowClient;
    
    @Value("${temporal.task-queue:default-task-queue}")
    private String taskQueue;

    public WorkflowController(WorkflowClient workflowClient) {
        this.workflowClient = workflowClient;
    }

    @PostMapping("/greet")
    public String startGreetingWorkflow(@RequestParam String name) {
        // Create workflow stub
        GreetingWorkflow workflow = workflowClient.newWorkflowStub(
            GreetingWorkflow.class,
            WorkflowOptions.newBuilder()
                .setTaskQueue(taskQueue)
                .setWorkflowId("greeting-workflow-" + System.currentTimeMillis())
                .build()
        );

        // Execute workflow synchronously
        String result = workflow.getGreeting(name);
        
        return result;
    }
}
