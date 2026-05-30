# gRPC FieldMask Demo with Spring Boot

This project demonstrates the use of **gRPC `google.protobuf.FieldMask`** for sparse field selection (GraphQL-style subset querying and partial updates) in backend-to-backend communication. 

By using FieldMasks, microservices can communicate over a high-performance binary protocol (gRPC) while requesting only the specific fields they need, eliminating data over-fetching and saving CPU/network resources.

---

## Project Structure

The project is structured as a Maven multi-module application:

```
├── pom.xml                               # Parent POM with dependency management
├── shared-proto/                         # Proto files & generated Java sources
│   ├── src/main/proto/fund.proto         # Protobuf definitions for Fund model & service
│   └── pom.xml
├── fund-reference-service/               # gRPC Server (Port 9090)
│   ├── src/main/java/.../FundReferenceApplication.java
│   ├── src/main/java/.../service/FundReferenceServiceImpl.java
│   └── src/main/resources/application.yml
└── client-service/                       # REST Client/Gateway (Port 8080)
    ├── src/main/java/.../ClientApplication.java
    ├── src/main/java/.../controller/FundClientController.java
    └── src/main/resources/application.yml
```

### Components

1. **`shared-proto`**: Holds the proto schemas and compiles them using the `protobuf-maven-plugin`. The key message models are configured for CRUD operations:
   - `CreateFundRequest`
   - `GetFundRequest`
   - `UpdateFundRequest`
   - `DeleteFundRequest`
2. **`fund-reference-service`**: Implements the gRPC service. It maintains an in-memory repository populated with 10 static funds.
   - Filters responses using `FieldMaskUtil.merge(mask, source, builder)`.
   - Supports partial updates (`PATCH`-like behavior) during `UpdateFund` operations by merging only the specified path fields.
3. **`client-service`**: Exposes standard REST endpoints. Translates HTTP `?fields=fund_id,name` query parameters into a Protobuf `FieldMask` and calls the gRPC backend.

---

## Build & Setup Gotchas

### 1. Protobuf Maven Plugin Clean Build Failure
* **Symptom**: On clean builds, Maven may fail with:
  `Configuration error: Proto path element is not a directory: ...\target\protoc-dependencies\...`
* **Root Cause**: The `protobuf-maven-plugin` (version `0.6.1`) occasionally fails to extract or locate dependency directories under target directories during the custom compile task execution if a clean has deleted them.
* **Resolution**:
  - Run a standard non-clean compile first:
    ```bash
    mvn compile
    ```
  - Alternatively, compile the `shared-proto` module individually:
    ```bash
    mvn compile -pl shared-proto
    ```
  - Once the target directories and protoc directories are generated, full builds (`mvn clean compile`) will succeed without errors.

### 2. Java Version
* This project is compiled using **Java 21**. Make sure your local JDK version matches.

---

## Running the Services

You can start both applications from your IDE or the command line:

### 1. Start the gRPC Server (`fund-reference-service`)
```bash
mvn spring-boot:run -pl fund-reference-service
```
* **Runs on**: gRPC port `9090` (configured in `application.yml`).

### 2. Start the REST Client (`client-service`)
```bash
mvn spring-boot:run -pl client-service
```
* **Runs on**: HTTP port `8080` (configured in `application.yml`).

---

## PROJECT FUNCTIONALITY : HOW TO USE THE ENDPOINTS

This section describes how to interact with the HTTP REST endpoints exposed by `client-service` (port `8080`) to test the FieldMask capabilities.

### 1. Retrieve a Fund (GET) - Full Payload
* **Endpoint URL**: `GET http://localhost:8080/api/funds/{id}`
* **PowerShell Test Command**:
  ```powershell
  Invoke-RestMethod -Uri 'http://localhost:8080/api/funds/FUND-001' | ConvertTo-Json
  ```
* **HTTP Response Payload**:
  ```json
  {
    "fundId": "FUND-001",
    "name": "Vanguard S&P 500 ETF",
    "ticker": "VOO",
    "assetClass": "Equity",
    "netAssetValue": 485.25,
    "currency": "USD",
    "manager": "Vanguard Group",
    "custodian": "State Street Bank",
    "country": "USA",
    "expenseRatio": 0.03,
    "totalAssets": 1140000.0,
    "status": "ACTIVE",
    "inceptionDate": "2010-09-07",
    "ytdReturn": 11.2,
    "oneYearReturn": 26.5,
    "threeYearReturn": 8.8,
    "fiveYearReturn": 14.2,
    "riskProfile": "MEDIUM_HIGH",
    "minInvestment": 100.0,
    "maxInvestment": 9.99999999E8
  }
  ```

---

### 2. Retrieve a Fund (GET) - Sparse Fields via FieldMask
Requests only a subset of fields (`fund_id`, `name`, `ticker`, `net_asset_value`, `expense_ratio`) using the `fields` query parameter.
* **Endpoint URL**: `GET http://localhost:8080/api/funds/{id}?fields={comma-separated-fields}`
* **PowerShell Test Command**:
  ```powershell
  Invoke-RestMethod -Uri 'http://localhost:8080/api/funds/FUND-001?fields=fund_id,name,ticker,net_asset_value,expense_ratio' | ConvertTo-Json
  ```
* **HTTP Response Payload**:
  ```json
  {
    "fundId": "FUND-001",
    "name": "Vanguard S&P 500 ETF",
    "ticker": "VOO",
    "netAssetValue": 485.25,
    "expenseRatio": 0.03
  }
  ```

---

### 3. Create a Fund (POST) - With Response FieldMask
Creates a new fund and requests that the response only contain a subset of fields.
* **Endpoint URL**: `POST http://localhost:8080/api/funds?fields={comma-separated-fields}`
* **PowerShell Test Command**:
  ```powershell
  Invoke-RestMethod -Uri 'http://localhost:8080/api/funds?fields=fund_id,name,manager,expense_ratio' `
                    -Method Post `
                    -Body '{"fundId":"FUND-101","name":"Antigravity Growth Fund","ticker":"AGGF","assetClass":"Tech Equity","netAssetValue":150.0,"currency":"USD","manager":"Antigravity Capital","expenseRatio":0.45}' `
                    -ContentType 'application/json' | ConvertTo-Json
  ```
* **HTTP Request Payload**:
  ```json
  {
    "fundId": "FUND-101",
    "name": "Antigravity Growth Fund",
    "ticker": "AGGF",
    "assetClass": "Tech Equity",
    "netAssetValue": 150.0,
    "currency": "USD",
    "manager": "Antigravity Capital",
    "expenseRatio": 0.45
  }
  ```
* **HTTP Response Payload**:
  ```json
  {
    "fundId": "FUND-101",
    "name": "Antigravity Growth Fund",
    "manager": "Antigravity Capital",
    "expenseRatio": 0.45
  }
  ```

---

### 4. Partial Update (PUT) - With FieldMask Update & Response Filter
Updates specific fields (`name`, `manager`) in the database, ignoring other fields (such as `ticker`) passed in the request body, and returns only the updated fields.
* **Endpoint URL**: `PUT http://localhost:8080/api/funds/{id}?fields={comma-separated-fields}`
* **PowerShell Test Command**:
  ```powershell
  Invoke-RestMethod -Uri 'http://localhost:8080/api/funds/FUND-101?fields=name,manager' `
                    -Method Put `
                    -Body '{"name": "Antigravity Growth Fund v2", "manager": "Antigravity Capital Group", "ticker": "BAD_TICKER"}' `
                    -ContentType 'application/json' | ConvertTo-Json
  ```
* **HTTP Request Payload**:
  ```json
  {
    "name": "Antigravity Growth Fund v2",
    "manager": "Antigravity Capital Group",
    "ticker": "BAD_TICKER"
  }
  ```
* **HTTP Response Payload**:
  ```json
  {
    "name": "Antigravity Growth Fund v2",
    "manager": "Antigravity Capital Group"
  }
  ```
* **Verification (Getting the full updated resource)**:
  ```powershell
  Invoke-RestMethod -Uri 'http://localhost:8080/api/funds/FUND-101' | ConvertTo-Json
  ```
  *Response proves only `name` and `manager` updated, while `ticker` remained `"AGGF"` and other fields remained preserved:*
  ```json
  {
    "fundId": "FUND-101",
    "name": "Antigravity Growth Fund v2",
    "ticker": "AGGF",
    "assetClass": "Tech Equity",
    "netAssetValue": 150.0,
    "currency": "USD",
    "manager": "Antigravity Capital Group",
    "expenseRatio": 0.45
  }
  ```

---

### 5. Delete a Fund (DELETE) - With Response FieldMask
Deletes a fund from the store and returns a subset representation of the deleted object.
* **Endpoint URL**: `DELETE http://localhost:8080/api/funds/{id}?fields={comma-separated-fields}`
* **PowerShell Test Command**:
  ```powershell
  Invoke-RestMethod -Uri 'http://localhost:8080/api/funds/FUND-101?fields=fund_id,name' -Method Delete | ConvertTo-Json
  ```
* **HTTP Response Payload**:
  ```json
  {
    "fundId": "FUND-101",
    "name": "Antigravity Growth Fund v2"
  }
  ```
* **Verification of Deletion (Returns 404)**:
  ```powershell
  Invoke-RestMethod -Uri 'http://localhost:8080/api/funds/FUND-101'
  ```
  *Response:*
  ```json
  {
    "error": "Fund not found with ID: FUND-101"
  }
  ```

---

## STUB CALL METHOD

This section demonstrates how the client can communicate with the backend purely using gRPC (RPC calls) via direct stub method invocations rather than wrapping calls in REST endpoints.

We have a startup runner class [FundClientRunner.java](file:///d:/Work/Projects/GeminiCLI/gRPC%20FieldMask/client-service/src/main/java/com/example/client/runner/FundClientRunner.java) which implements Spring's `CommandLineRunner`.

When `client-service` starts up, this component automatically executes the following Java-level RPC invocations on the blocking stub `@GrpcClient("fund-service")`:

### 1. Direct RPC: `CreateFund`
```java
FieldMask createMask = FieldMaskUtil.fromString("fund_id,name,manager");
CreateFundRequest createRequest = CreateFundRequest.newBuilder()
        .setFund(newFund)
        .setFieldMask(createMask)
        .build();

CreateFundResponse createResponse = stub.createFund(createRequest);
```
* **Client-Side Terminal Output**:
  ```
  [RPC Client] --- Executing CreateFund RPC ---
  [RPC Client] CreateFund Response (Filtered by FieldMask):
  fund_id: "FUND-RPC-99"
  name: "Direct RPC Growth Fund"
  manager: "RPC Asset Management"
  ```

### 2. Direct RPC: `GetFund` (Sparse Field Selection)
```java
FieldMask getMask = FieldMaskUtil.fromString("fund_id,ticker,net_asset_value");
GetFundRequest getRequest = GetFundRequest.newBuilder()
        .setFundId("FUND-RPC-99")
        .setFieldMask(getMask)
        .build();

GetFundResponse getResponse = stub.getFund(getRequest);
```
* **Client-Side Terminal Output**:
  ```
  [RPC Client] --- Executing GetFund RPC ---
  [RPC Client] GetFund Response (Filtered by FieldMask):
  fund_id: "FUND-RPC-99"
  ticker: "DRGF"
  net_asset_value: 210.5
  ```

### 3. Direct RPC: `UpdateFund` (Partial Update / Patch Semantics)
```java
FieldMask updateMask = FieldMaskUtil.fromString("name,net_asset_value");
UpdateFundRequest updateRequest = UpdateFundRequest.newBuilder()
        .setFund(Fund.newBuilder()
                .setFundId("FUND-RPC-99")
                .setName("Direct RPC Growth Fund V2")
                .setNetAssetValue(225.75)
                .setTicker("IGNORED_TICKER") // Not in FieldMask, should be ignored
                .build())
        .setFieldMask(updateMask)
        .build();

UpdateFundResponse updateResponse = stub.updateFund(updateRequest);
```
* **Verification (Getting the Full Object state)**:
  ```java
  GetFundResponse verifyResponse = stub.getFund(GetFundRequest.newBuilder()
          .setFundId("FUND-RPC-99")
          .setFieldMask(FieldMask.getDefaultInstance()) // Empty FieldMask gets full object
          .build());
  ```
* **Client-Side Terminal Output**:
  ```
  [RPC Client] --- Executing UpdateFund RPC ---
  [RPC Client] UpdateFund Response (Filtered by FieldMask):
  name: "Direct RPC Growth Fund V2"
  net_asset_value: 225.75
  
  [RPC Client] --- Executing GetFund RPC (Full Object Verification) ---
  [RPC Client] Verify Full State (Ticker remains DRGF, not IGNORED_TICKER):
  fund_id: "FUND-RPC-99"
  name: "Direct RPC Growth Fund V2"
  ticker: "DRGF"
  asset_class: "Multi-Asset"
  net_asset_value: 225.75
  currency: "EUR"
  manager: "RPC Asset Management"
  expense_ratio: 0.65
  ```

### 4. Direct RPC: `DeleteFund`
```java
FieldMask deleteMask = FieldMaskUtil.fromString("fund_id,name");
DeleteFundRequest deleteRequest = DeleteFundRequest.newBuilder()
        .setFundId("FUND-RPC-99")
        .setFieldMask(deleteMask)
        .build();

DeleteFundResponse deleteResponse = stub.deleteFund(deleteRequest);
```
* **Client-Side Terminal Output**:
  ```
  [RPC Client] --- Executing DeleteFund RPC ---
  [RPC Client] DeleteFund Response (Filtered by FieldMask):
  fund_id: "FUND-RPC-99"
  name: "Direct RPC Growth Fund V2"
  ```

---

## HOW THIS SERVICE CAN SERVE UI IN TEXT AND BACKEND TO BACKEND IN BINARY FORMAT : BFF / REST API Gateway pattern

### 1. What `MediaType.APPLICATION_JSON` actually does

Setting `contentType(MediaType.APPLICATION_JSON)` only **declares the HTTP `Content-Type` response header** as `application/json`. It is a *metadata signal* to the HTTP client. It performs **zero transformation** on the body bytes.

What actually performs the conversion from binary Protobuf object to a human-readable JSON string is this line:
```java
String json = JsonFormat.printer().print(response.getFund());
```
`JsonFormat.printer()` from `protobuf-java-util` is doing the actual work — it walks the Protobuf message reflectively, reads each field, and serializes them into a standard JSON string (e.g., `camelCase` field names following the JSON naming convention). By the time `body(json)` is called, you already have a plain `java.lang.String`.

So the roles are:
| Code | Role |
|:---|:---|
| `JsonFormat.printer().print(fund)` | **Performs** the binary → JSON text conversion |
| `contentType(APPLICATION_JSON)` | **Declares** to the HTTP client what format the body is in |

### 2. Would an Angular UI's browser network tab show human-readable payloads?

**Yes, completely.** Here is exactly what happens in the full chain:

```
Angular (Browser)
    → HTTP GET /api/funds/FUND-001
    ↓
client-service (Spring REST)
    → gRPC binary call → stub.getFund(request) [binary over HTTP/2]
    ← binary Protobuf response bytes
    → JsonFormat.printer().print(response.getFund()) [convert to JSON String]
    ← HTTP 200, Content-Type: application/json, body: "{ ... }"
    ↑
Angular receives plain JSON text
```

In Chrome DevTools → Network tab:
* The **Request Headers** will show `Accept: application/json, text/plain, */*` (standard Angular `HttpClient` default).
* The **Response Headers** will show `Content-Type: application/json`.
* The **Preview / Response** tab will display the payload as **pretty-printed, human-readable JSON**, which Chrome renders because the `Content-Type` header tells DevTools it is JSON.

So the gRPC-binary communication is **completely invisible to the browser and to Angular developers**. All they see is standard REST+JSON.

### 3. Why this is actually a known architecture pattern

What your `client-service` is implementing is a classical **API Gateway / Backend for Frontend (BFF)** pattern:

* The **inner boundary** (`client-service` ↔ `fund-reference-service`) uses gRPC (fast, efficient, binary, typed).
* The **outer boundary** (`Angular` ↔ `client-service`) uses REST/JSON (debuggable, browser-compatible, human-readable).

This gives you the best of both worlds — gRPC performance for backend-to-backend traffic, and full browser/Angular DevTools debuggability on the frontend boundary.
