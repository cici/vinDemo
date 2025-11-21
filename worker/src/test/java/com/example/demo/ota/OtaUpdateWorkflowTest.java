package com.example.demo.ota;

import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowOptions;
import io.temporal.testing.TestWorkflowEnvironment;
import io.temporal.worker.Worker;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit tests for OtaUpdateWorkflow using Temporal TestWorkflowEnvironment.
 * Uses TestOtaUpdateActivitiesImpl with minimal delays for fast test execution.
 */
class OtaUpdateWorkflowTest {

    private static final String TASK_QUEUE = "test-task-queue";

    private TestWorkflowEnvironment testEnv;
    private Worker worker;
    private WorkflowClient client;
    private OtaUpdateActivities testActivities;

    @BeforeEach
    void setUp() {
        testEnv = TestWorkflowEnvironment.newInstance();
        worker = testEnv.newWorker(TASK_QUEUE);
        testActivities = new TestOtaUpdateActivitiesImpl();

        worker.registerWorkflowImplementationTypes(OtaUpdateWorkflowImpl.class);
        worker.registerActivitiesImplementations(testActivities);

        client = testEnv.getWorkflowClient();
        testEnv.start();
    }

    @AfterEach
    void tearDown() {
        testEnv.close();
    }

    @Test
    @DisplayName("Workflow executes successfully with tokenized VIN")
    void testWorkflowExecutesSuccessfully() {
        // Given
        String tokenizedVin = "abc123tokenized456def";

        // When
        OtaUpdateWorkflow workflow = client.newWorkflowStub(
            OtaUpdateWorkflow.class,
            WorkflowOptions.newBuilder()
                .setTaskQueue(TASK_QUEUE)
                .setWorkflowId("test-ota-workflow-" + System.currentTimeMillis())
                .build()
        );

        Instant startTime = Instant.now();
        OtaUpdateResult result = workflow.executeUpdate(tokenizedVin);
        Instant endTime = Instant.now();

        // Then
        assertThat(result).isNotNull();
        assertThat(result.tokenizedVin()).isEqualTo(tokenizedVin);
        assertThat(result.status())
            .isIn(OtaUpdateResult.STATUS_SUCCESS, OtaUpdateResult.STATUS_FAILED);
        assertThat(result.completedAt()).isNotNull();
        assertThat(result.completedAt())
            .isAfterOrEqualTo(startTime.minus(Duration.ofSeconds(1)))
            .isBeforeOrEqualTo(endTime.plus(Duration.ofSeconds(1)));
    }

    @Test
    @DisplayName("Result structure contains all required fields")
    void testResultStructure() {
        // Given
        String tokenizedVin = "structure-test-vin-789";

        // When
        OtaUpdateWorkflow workflow = client.newWorkflowStub(
            OtaUpdateWorkflow.class,
            WorkflowOptions.newBuilder()
                .setTaskQueue(TASK_QUEUE)
                .setWorkflowId("test-structure-workflow-" + System.currentTimeMillis())
                .build()
        );

        OtaUpdateResult result = workflow.executeUpdate(tokenizedVin);

        // Then
        assertThat(result.tokenizedVin())
            .isNotNull()
            .isNotEmpty()
            .isEqualTo(tokenizedVin);

        assertThat(result.status())
            .isNotNull()
            .isNotEmpty()
            .matches(s -> s.equals(OtaUpdateResult.STATUS_SUCCESS) ||
                         s.equals(OtaUpdateResult.STATUS_FAILED));

        assertThat(result.completedAt())
            .isNotNull()
            .isBefore(Instant.now().plus(Duration.ofSeconds(1)));
    }

    @Test
    @DisplayName("Validates approximate 90/10 success/failure ratio over 20 runs")
    void testSuccessFailureRatio() {
        // Given - Use 20 runs for reasonable test time while still validating ratio
        int totalRuns = 20;
        int successCount = 0;
        int failureCount = 0;

        // When
        for (int i = 0; i < totalRuns; i++) {
            OtaUpdateWorkflow workflow = client.newWorkflowStub(
                OtaUpdateWorkflow.class,
                WorkflowOptions.newBuilder()
                    .setTaskQueue(TASK_QUEUE)
                    .setWorkflowId("test-ratio-workflow-" + i)
                    .build()
            );

            OtaUpdateResult result = workflow.executeUpdate("ratio-test-vin-" + i);

            if (OtaUpdateResult.STATUS_SUCCESS.equals(result.status())) {
                successCount++;
            } else if (OtaUpdateResult.STATUS_FAILED.equals(result.status())) {
                failureCount++;
            }
        }

        // Then - Expect approximately 90% success rate (allow wider variance for smaller sample)
        double successRate = (double) successCount / totalRuns;
        assertThat(successCount + failureCount).isEqualTo(totalRuns);
        // With 20 runs and 90% success rate, expect at least 70% success due to variance
        assertThat(successRate)
            .isGreaterThanOrEqualTo(0.70)  // At least 70%
            .isLessThanOrEqualTo(1.0);     // At most 100%

        System.out.printf("Success: %d (%.1f%%), Failure: %d (%.1f%%)%n",
            successCount, successRate * 100,
            failureCount, (1 - successRate) * 100);
    }

    @Test
    @DisplayName("Integration test - workflow execution end-to-end")
    void testEndToEndWorkflowExecution() {
        // Given
        String tokenizedVin = "e2e-test-vin-abc123";

        // When
        OtaUpdateWorkflow workflow = client.newWorkflowStub(
            OtaUpdateWorkflow.class,
            WorkflowOptions.newBuilder()
                .setTaskQueue(TASK_QUEUE)
                .setWorkflowId("test-e2e-workflow-" + System.currentTimeMillis())
                .build()
        );

        // Execute workflow
        OtaUpdateResult result = workflow.executeUpdate(tokenizedVin);

        // Then - Verify complete workflow execution
        assertThat(result).isNotNull();

        // Verify VIN is preserved through workflow
        assertThat(result.tokenizedVin()).isEqualTo(tokenizedVin);

        // Verify status is valid
        assertThat(result.status())
            .isIn(OtaUpdateResult.STATUS_SUCCESS, OtaUpdateResult.STATUS_FAILED);

        // Verify completion timestamp is recent
        assertThat(result.completedAt())
            .isAfter(Instant.now().minus(Duration.ofMinutes(1)))
            .isBefore(Instant.now().plus(Duration.ofSeconds(5)));

        System.out.printf("E2E Test Result: VIN=%s, Status=%s, CompletedAt=%s%n",
            result.tokenizedVin(), result.status(), result.completedAt());
    }
}
