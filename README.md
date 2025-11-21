# Spring Boot + Temporal Demo

A multi-module Spring Boot application integrated with Temporal workflow orchestration and VIN tokenization.

## Prerequisites

- Java 17+
- Temporal Server running locally (or configured remote instance)

## Starting Temporal Server

### Option 1: Using Docker
```bash
docker run -p 7233:7233 temporalio/auto-setup:latest
```

### Option 2: Using Temporal CLI
```bash
temporal server start-dev
```

### Create Search Attributes

After starting the Temporal server, create the required search attributes:

```bash
temporal operator search-attribute create --namespace default --name VinToken --type Keyword
```

## Configuration

Temporal settings can be configured in `src/main/resources/application.properties`:

```properties
temporal.service-url=localhost:7233
temporal.namespace=default
temporal.task-queue=ota-update-queue
```

## Project Structure

This is a multi-module Gradle project with the following modules:

```
vinDemo/
├── tokenization-lib/          # Standalone VIN tokenization library (Java library, no Spring)
│   └── src/main/java/
│       └── com/example/demo/tokenization/
│           ├── VinTokenizer.java
│           └── HmacSha256VinTokenizer.java
├── worker/                    # Temporal worker service (Port 8081)
│   └── src/main/java/
│       └── com/example/demo/
│           ├── WorkerApplication.java
│           ├── config/TemporalConfig.java
│           ├── workflow/      # Workflow interfaces and implementations
│           ├── activity/      # Activity interfaces and implementations
│           └── worker/TemporalWorkerStarter.java
├── backend-service/           # REST API for tokenization (Port 8082)
│   └── src/main/java/
│       └── com/example/demo/
│           ├── BackendServiceApplication.java
│           └── config/        # CORS configuration for browser extensions
└── client-ui/                 # Web UI for triggering workflows (Port 8080)
    └── src/main/java/
        └── com/example/demo/
            ├── ClientUiApplication.java
            ├── controller/WorkflowController.java
            └── config/
```

### Module Descriptions

- **tokenization-lib**: Pure Java library for VIN tokenization using HMAC-SHA256. Can be published to Maven and used independently.
- **worker**: Spring Boot service that runs Temporal workers to execute workflows and activities.
- **backend-service**: Spring Boot REST API service for VIN tokenization with CORS support for browser extensions.
- **client-ui**: Spring Boot web application providing UI for triggering workflows.

## Building the Project

Build all modules:
```bash
./gradlew build
```

Build a specific module:
```bash
./gradlew :tokenization-lib:build
./gradlew :worker:build
./gradlew :backend-service:build
./gradlew :client-ui:build
```

Publish tokenization-lib to local Maven repository:
```bash
./gradlew :tokenization-lib:publishToMavenLocal
```

## Running the Application

The application consists of three separate services that should be run in different terminals:

### 1. Start Temporal Server
```bash
# Option 1: Docker
docker run -p 7233:7233 -p 8233:8233 temporalio/auto-setup:latest

# Option 2: Temporal CLI
temporal server start-dev
```

### 2. Start Worker Service (Port 8081)
```bash
./gradlew :worker:bootRun
```

### 3. Start Backend Service (Port 8082)
```bash
./gradlew :backend-service:bootRun
```

### 4. Start Client UI (Port 8080)
```bash
./gradlew :client-ui:bootRun
```

## Testing the Workflow

The application is configured to run OTA update workflows on the `ota-update-queue`.

## Viewing Workflows

You can monitor workflows using:
- **Temporal Web UI**: http://localhost:8233 (if using Temporal CLI)
- **Temporal CLI**: `temporal workflow list`

## Building

```bash
./gradlew build
```

## Running Tests

Tests use Temporal's `TestWorkflowEnvironment` to avoid requiring a running Temporal server:

```bash
./gradlew test
```

## Creating Your Own Workflows

1. **Define a workflow interface**:
```java
@WorkflowInterface
public interface MyWorkflow {
    @WorkflowMethod
    String execute(String input);
}
```

2. **Implement the workflow**:
```java
public class MyWorkflowImpl implements MyWorkflow {
    @Override
    public String execute(String input) {
        // workflow logic
        return result;
    }
}
```

3. **Register in `TemporalWorkerStarter`**:
```java
worker.registerWorkflowImplementationTypes(MyWorkflowImpl.class);
```

4. **Trigger via client**:
```java
MyWorkflow workflow = workflowClient.newWorkflowStub(
    MyWorkflow.class,
    WorkflowOptions.newBuilder()
        .setTaskQueue("ota-update-queue")
        .setWorkflowId("my-workflow-id")
        .build()
);
String result = workflow.execute("input");
```
