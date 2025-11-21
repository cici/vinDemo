package com.example.demo.controller;

import com.example.demo.ota.OtaUpdateWorkflow;
import com.example.demo.tokenization.VinTokenizer;
import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowOptions;
import io.temporal.common.SearchAttributeKey;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * REST Controller for OTA Update operations.
 * Provides endpoints to trigger OTA software updates via Temporal workflows.
 */
@RestController
@RequestMapping("/ota")
public class OtaController {

    private static final Logger logger = LoggerFactory.getLogger(OtaController.class);
    private static final SearchAttributeKey<String> VIN_TOKEN_KEY = SearchAttributeKey.forKeyword("VinToken");

    private final WorkflowClient workflowClient;
    private final VinTokenizer vinTokenizer;

    @Value("${temporal.ota-update-queue:ota-update-queue}")
    private String otaTaskQueue;

    @Value("${temporal.ui-url:http://localhost:8233}")
    private String temporalUiUrl;

    public OtaController(WorkflowClient workflowClient, VinTokenizer vinTokenizer) {
        this.workflowClient = workflowClient;
        this.vinTokenizer = vinTokenizer;
    }

    /**
     * Triggers an OTA update workflow for the specified VIN.
     * The VIN is tokenized before being passed to the workflow.
     *
     * @param vin The Vehicle Identification Number (17 characters)
     * @return Response containing workflow ID and Temporal UI link
     */
    @PostMapping("/trigger")
    public ResponseEntity<OtaTriggerResponse> triggerOtaUpdate(@RequestParam String vin) {
        // Validate VIN format (17 alphanumeric characters, excluding I, O, Q)
        if (vin == null || !vin.matches("[A-HJ-NPR-Z0-9]{17}")) {
            logger.warn("Invalid VIN format received");
            return ResponseEntity.badRequest()
                .body(new OtaTriggerResponse(null, null, "Invalid VIN format. Must be 17 characters (A-Z excluding I,O,Q, and 0-9)"));
        }

        // Tokenize VIN - NEVER log the plaintext VIN
        String tokenizedVin = vinTokenizer.tokenize(vin);
        logger.info("Triggering OTA update for tokenized VIN: {}", tokenizedVin);

        // Generate unique workflow ID
        String workflowId = "ota-update-" + UUID.randomUUID();

        // Create workflow options with search attributes
        WorkflowOptions options = WorkflowOptions.newBuilder()
            .setTaskQueue(otaTaskQueue)
            .setWorkflowId(workflowId)
            .setTypedSearchAttributes(
                io.temporal.common.SearchAttributes.newBuilder()
                    .set(VIN_TOKEN_KEY, tokenizedVin)
                    .build()
            )
            .build();

        // Create workflow stub and start asynchronously
        OtaUpdateWorkflow workflow = workflowClient.newWorkflowStub(OtaUpdateWorkflow.class, options);
        WorkflowClient.start(workflow::executeUpdate, tokenizedVin);

        logger.info("OTA update workflow started: {}", workflowId);

        // Build Temporal UI link
        String temporalLink = String.format("%s/namespaces/default/workflows/%s", temporalUiUrl, workflowId);

        return ResponseEntity.ok(new OtaTriggerResponse(workflowId, temporalLink, "OTA update workflow started successfully"));
    }

    /**
     * Returns the OTA update form page.
     */
    @GetMapping
    public String getOtaForm() {
        return "redirect:/ota-update.html";
    }

    /**
     * Response object for OTA trigger endpoint.
     */
    public record OtaTriggerResponse(
        String workflowId,
        String temporalUiLink,
        String message
    ) {}
}
