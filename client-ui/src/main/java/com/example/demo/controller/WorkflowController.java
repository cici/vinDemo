package com.example.demo.controller;

import io.temporal.client.WorkflowClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/workflow")
public class WorkflowController {

    private final WorkflowClient workflowClient;
    
    @Value("${temporal.task-queue:ota-update-queue}")
    private String taskQueue;

    public WorkflowController(WorkflowClient workflowClient) {
        this.workflowClient = workflowClient;
    }

    // Add OTA workflow endpoints here as needed
}
