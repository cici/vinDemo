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

## Using the REST API

The backend service (port 8082) provides a REST API for VIN tokenization, designed for browser extension integration.

### Available Endpoints

#### Health Check
```bash
GET http://localhost:8082/api/tokenize/health
```

Response:
```json
{
  "status": "UP",
  "service": "tokenization-api"
}
```

#### Tokenize Single VIN
```bash
POST http://localhost:8082/api/tokenize
Content-Type: application/json

{
  "vin": "1HGBH41JXMN109186"
}
```

Response:
```json
{
  "token": "a1b2c3d4e5f6..."
}
```

#### Tokenize Multiple VINs (Batch)
```bash
POST http://localhost:8082/api/tokenize/batch
Content-Type: application/json

{
  "vins": ["1HGBH41JXMN109186", "2HGBH41JXMN109187"]
}
```

Response:
```json
{
  "tokens": {
    "1HGBH41JXMN109186": "a1b2c3d4e5f6...",
    "2HGBH41JXMN109187": "b2c3d4e5f6a1..."
  }
}
```

### CORS Configuration

The API is configured to accept requests from browser extensions:
- Chrome extensions: `chrome-extension://*`
- Firefox extensions: `moz-extension://*`

### Example: Using curl

```bash
# Tokenize a single VIN
curl -X POST http://localhost:8082/api/tokenize \
  -H "Content-Type: application/json" \
  -d '{"vin":"1HGBH41JXMN109186"}'

# Tokenize multiple VINs
curl -X POST http://localhost:8082/api/tokenize/batch \
  -H "Content-Type: application/json" \
  -d '{"vins":["1HGBH41JXMN109186","2HGBH41JXMN109187"]}'
```

## Testing the Workflow

The application is configured to run OTA update workflows on the `ota-update-queue`.

## Viewing Workflows

You can monitor workflows using:
- **Temporal Web UI**: http://localhost:8233 (if using Temporal CLI)
- **Temporal CLI**: `temporal workflow list`

## Browser Extension for VIN Search

A browser extension is provided to automatically tokenize VIN searches in the Temporal UI, maintaining privacy compliance.

### Features

- Automatically detects and tokenizes VIN patterns in Temporal UI search fields
- Configurable backend URL and authentication
- Works with Chrome and Firefox (Manifest V3)
- Ensures no plaintext VINs are sent to Temporal

### Installation

#### Chrome

1. Open Chrome and navigate to `chrome://extensions/`
2. Enable "Developer mode" (toggle in the top right)
3. Click "Load unpacked"
4. Select the `extension/` directory from this project
5. The extension icon should appear in your browser toolbar

#### Firefox

1. Open Firefox and navigate to `about:debugging`
2. Click "This Firefox" in the left sidebar
3. Click "Load Temporary Add-on"
4. Navigate to the `extension/` directory and select `manifest.json`
5. The extension will be loaded temporarily (until Firefox is restarted)

### Configuration

1. Click the extension icon in your browser toolbar
2. Configure the settings:
   - **Backend URL**: `http://localhost:8082` (default)
   - **JWT Token**: `poc-token-123` (default POC token)
3. Click "Save Configuration"

### Usage

1. Ensure the backend service is running: `./gradlew :backend-service:bootRun`
2. Navigate to Temporal UI at http://localhost:8233
3. Enter a VIN in the search field (e.g., `1HGBH41JXMN109186`)
4. The extension automatically tokenizes the VIN and searches with the token
5. Search results show workflows with the tokenized VIN (no plaintext)

### POC Authentication Token

The extension uses a simple static JWT token for POC purposes: `poc-token-123`

**⚠️ Security Warning**: This is a proof-of-concept implementation only. For production:
- Implement proper OAuth 2.0 authentication
- Use secure token storage and rotation
- Add token expiration and refresh mechanisms
- Implement proper API key management

See `extension/README.md` for detailed documentation.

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
