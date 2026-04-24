# 🏫 Smart Campus Sensor & Room Management API
 
A RESTful API built with **JAX-RS (Jersey)** and **Grizzly HTTP Server** for the University of Westminster's Smart Campus initiative. This API manages Rooms, Sensors, and Sensor Readings across the campus infrastructure.
 
> **Module:** 5COSC022W — Client-Server Architectures (2025/26)
 
---
 
## 📋 Table of Contents
 
- [API Overview](#api-overview)
- [Project Structure](#project-structure)
- [Technology Stack](#technology-stack)
- [Build & Run Instructions](#build--run-instructions)
- [API Endpoints](#api-endpoints)
- [Sample curl Commands](#sample-curl-commands)
- [Error Handling](#error-handling)
- [Report: Conceptual Questions](#report-conceptual-questions)
---
 
## API Overview
 
The Smart Campus API provides a seamless interface for campus facilities managers and automated building systems. It exposes three core resource collections:
 
| Resource | Base Path | Description |
|---|---|---|
| Discovery | `GET /api/v1` | API metadata and navigation links |
| Rooms | `/api/v1/rooms` | Campus room management |
| Sensors | `/api/v1/sensors` | Sensor registration and management |
| Readings | `/api/v1/sensors/{id}/readings` | Historical sensor data |
 
**Base URL:** `http://localhost:8080/api/v1`
 
---
 
## Project Structure
 
```
SmartCampusAPI/
├── src/main/java/com/smartcampus/
│   ├── Main.java                        # Grizzly server entry point
│   ├── SmartCampusApplication.java      # JAX-RS Application config (@ApplicationPath)
│   ├── config/
│   ├── model/
│   │   ├── Room.java
│   │   ├── Sensor.java
│   │   ├── SensorReading.java
│   │   └── ErrorResponse.java
│   ├── resource/
│   │   ├── DiscoveryResource.java       # GET /api/v1
│   │   ├── SensorRoomResource.java      # /api/v1/rooms
│   │   ├── SensorResource.java          # /api/v1/sensors
│   │   └── SensorReadingResource.java   # /api/v1/sensors/{id}/readings
│   ├── store/
│   │   └── DataStore.java               # Singleton in-memory data store
│   ├── exception/
│   │   ├── RoomNotEmptyException.java
│   │   ├── LinkedResourceNotFoundException.java
│   │   └── SensorUnavailableException.java
│   ├── mapper/
│   │   ├── RoomNotEmptyExceptionMapper.java
│   │   ├── LinkedResourceNotFoundExceptionMapper.java
│   │   ├── SensorUnavailableExceptionMapper.java
│   │   └── GlobalExceptionMapper.java
│   └── filter/
│       └── LoggingFilter.java
└── pom.xml
```
 
---
 
## Technology Stack
 
- **Java 11**
- **JAX-RS 2.1** (javax.ws.rs)
- **Jersey 2.39.1** (JAX-RS implementation)
- **Grizzly 2** (embedded HTTP server)
- **Jackson** (JSON serialisation)
- **Maven** (build tool)
- **In-memory storage** via `ConcurrentHashMap` and `CopyOnWriteArrayList`
---
 
## Build & Run Instructions
 
### Prerequisites
 
- Java 11 or higher installed
- Apache Maven 3.6+ installed
- No database or external services required
### Step 1 — Clone the Repository
 
```bash
git clone https://github.com/<your-username>/SmartCampusAPI.git
cd SmartCampusAPI
```
 
### Step 2 — Build the Project
 
```bash
mvn clean compile
```
 
### Step 3 — Run the Server
 
```bash
mvn exec:java -Dexec.mainClass="com.smartcampus.Main"
```
 
The server will start and print:
 
```
============================================
   Smart Campus Sensor & Room Management API
   5COSC022W Client-Server Architectures
============================================
 
Starting Grizzly HTTP server...
Jersey app started with endpoints available at http://localhost:8080/
Hit Ctrl-C to stop it...
```
 
### Step 4 — Verify the API is Running
 
Open your browser or run:
 
```bash
curl http://localhost:8080/api/v1
```
 
You should receive the discovery JSON response.
 
> **To stop the server:** Press `Ctrl+C` in the terminal.
 
---
 
## API Endpoints
 
### Discovery
 
| Method | Path | Description | Status |
|---|---|---|---|
| GET | `/api/v1` | API metadata and resource links | 200 |
 
### Rooms — `/api/v1/rooms`
 
| Method | Path | Description | Success Status |
|---|---|---|---|
| GET | `/rooms` | List all rooms | 200 |
| POST | `/rooms` | Create a new room | 201 |
| GET | `/rooms/{id}` | Get a specific room | 200 |
| PUT | `/rooms/{id}` | Update a room | 200 |
| DELETE | `/rooms/{id}` | Delete a room (cascading) | 204 |
| GET | `/rooms/{id}/sensors` | List sensors in a room | 200 |
 
### Sensors — `/api/v1/sensors`
 
| Method | Path | Description | Success Status |
|---|---|---|---|
| GET | `/sensors` | List all sensors (supports `?type=` filter) | 200 |
| POST | `/sensors` | Register a new sensor | 201 |
| GET | `/sensors/{id}` | Get a specific sensor | 200 |
| PUT | `/sensors/{id}` | Update a sensor | 200 |
| DELETE | `/sensors/{id}` | Delete a sensor and its readings | 204 |
 
### Sensor Readings — `/api/v1/sensors/{sensorId}/readings`
 
| Method | Path | Description | Success Status |
|---|---|---|---|
| GET | `/sensors/{id}/readings` | Get all readings for a sensor | 200 |
| POST | `/sensors/{id}/readings` | Add a new reading (updates sensor's `currentValue`) | 201 |
 
---
 
## Sample curl Commands
 
### 1. Get API Discovery Info
 
```bash
curl -X GET http://localhost:8080/api/v1 \
  -H "Accept: application/json"
```
 
**Expected response (200 OK):**
```json
{
  "name": "Smart Campus API",
  "version": "1.0",
  "status": "running",
  "links": {
    "rooms": "/api/v1/rooms",
    "sensors": "/api/v1/sensors"
  }
}
```
 
---
 
### 2. Create a New Room
 
```bash
curl -X POST http://localhost:8080/api/v1/rooms \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Library Quiet Study",
    "capacity": 50
  }'
```
 
**Expected response (201 Created):**
```json
{
  "id": "ROOM-1",
  "name": "Library Quiet Study",
  "capacity": 50,
  "sensorIds": []
}
```
 
---
 
### 3. Register a New Sensor (linked to a room)
 
```bash
curl -X POST http://localhost:8080/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{
    "type": "CO2",
    "status": "ACTIVE",
    "currentValue": 0.0,
    "roomId": "ROOM-1"
  }'
```
 
**Expected response (201 Created):**
```json
{
  "id": "SENSOR-1",
  "type": "CO2",
  "status": "ACTIVE",
  "currentValue": 0.0,
  "roomId": "ROOM-1"
}
```
 
---
 
### 4. Filter Sensors by Type
 
```bash
curl -X GET "http://localhost:8080/api/v1/sensors?type=CO2" \
  -H "Accept: application/json"
```
 
**Expected response (200 OK):** Returns only sensors of type `CO2`.
 
---
 
### 5. Post a Sensor Reading
 
```bash
curl -X POST http://localhost:8080/api/v1/sensors/SENSOR-1/readings \
  -H "Content-Type: application/json" \
  -d '{
    "value": 412.5
  }'
```
 
**Expected response (201 Created):**
```json
{
  "id": "READ-1",
  "timestamp": 1745484123456,
  "value": 412.5
}
```
 
> This also updates the `currentValue` on the parent sensor to `412.5`.
 
---
 
### 6. Attempt to Create a Sensor with a Non-Existent Room (Error Case)
 
```bash
curl -X POST http://localhost:8080/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{
    "type": "Temperature",
    "status": "ACTIVE",
    "roomId": "ROOM-999"
  }'
```
 
**Expected response (422 Unprocessable Entity):**
```json
{
  "status": 422,
  "error": "Linked Resource Not Found",
  "message": "Room with id 'ROOM-999' was not found. Cannot assign sensor to a non-existent room."
}
```
 
---
 
### 7. Get All Readings for a Sensor
 
```bash
curl -X GET http://localhost:8080/api/v1/sensors/SENSOR-1/readings \
  -H "Accept: application/json"
```
 
---
 
### 8. Delete a Room (Cascading)
 
```bash
curl -X DELETE http://localhost:8080/api/v1/rooms/ROOM-1
```
 
**Expected response: `204 No Content`**
 
---
 
## Error Handling
 
The API uses structured JSON error responses for all error scenarios. Stack traces are never exposed.
 
| Exception | HTTP Status | Scenario |
|---|---|---|
| `RoomNotEmptyException` | `409 Conflict` | Deleting a room that still has sensors (if business rule is enforced) |
| `LinkedResourceNotFoundException` | `422 Unprocessable Entity` | Referenced resource (e.g., `roomId`) does not exist |
| `SensorUnavailableException` | `403 Forbidden` | Posting a reading to a sensor in `MAINTENANCE` status |
| `GlobalExceptionMapper` | `500 Internal Server Error` | Any unexpected runtime error |
 
**Error response format:**
```json
{
  "status": 422,
  "error": "Linked Resource Not Found",
  "message": "A human-readable description of what went wrong."
}
```
 
---
 
## Report: Conceptual Questions
 
### Part 1 — Service Architecture & Setup
 
**Q1. What is the default lifecycle of a JAX-RS Resource class, and how does this impact in-memory data management?**
 
By default, resource classes in JAX-RS are request-scoped. This means that a new instance of a resource class is created for each incoming HTTP request, rather than sharing a single instance across all requests.
 
In this project, classes like `SensorRoomResource`, `SensorResource`, and `SensorReadingResource` follow this lifecycle. Because a new resource instance is created per request, these classes themselves cannot safely hold application state — any data stored in instance fields would be lost at the end of the request.
 
To address this, all shared data is managed by a separate `DataStore` singleton, accessed via `DataStore.getInstance()`. This class holds in-memory collections of rooms, sensors, and readings that persist across requests. Since multiple HTTP requests can arrive simultaneously, thread safety is critical. The implementation uses:
 
- `ConcurrentHashMap` for rooms and sensors, which allows safe concurrent reads and writes.
- `CopyOnWriteArrayList` for sensor readings, which is safe for concurrent iteration.
- `AtomicInteger` for generating unique IDs without synchronisation blocks.
This design keeps resource classes stateless and lightweight while centralising shared state in one thread-safe location, preventing race conditions and data inconsistencies under concurrent load.
 
---
 
**Q2. Why is HATEOAS considered a hallmark of advanced RESTful design, and how does it benefit client developers?**
 
HATEOAS (Hypermedia as the Engine of Application State) is the principle that API responses should contain links to related resources and actions, allowing clients to navigate the API dynamically without relying on hardcoded URLs or external documentation.
 
In this project, the `DiscoveryResource` at `GET /api/v1` demonstrates this by returning API metadata alongside navigational links to the primary collections (`/rooms`, `/sensors`).
 
This approach benefits client developers in several ways. Clients are not required to know the URL structure in advance — they can discover it at runtime by following links in responses. If endpoint paths change in future versions, only the discovery response needs updating rather than every client application. It also makes the API self-documenting, reducing reliance on static documentation that can quickly become outdated. Overall, HATEOAS reduces coupling between client and server and makes the API more adaptable and maintainable over time.
 
---
 
### Part 2 — Room Management
 
**Q3. What are the implications of returning only IDs vs. full room objects in a list response?**
 
Returning only IDs produces a very lightweight response, which is efficient in terms of network bandwidth, particularly when there are thousands of rooms. However, it forces the client to make a separate API call for each room to retrieve its details, which increases latency and the number of round trips.
 
Returning full room objects — as this project does at `GET /api/v1/rooms` — provides all necessary information in a single request, which simplifies client logic and reduces latency for typical use cases. The trade-off is a larger response payload. For this coursework, where rooms contain a modest number of fields, returning full objects is the more practical and user-friendly approach.
 
---
 
**Q4. Is the DELETE operation idempotent in this implementation?**
 
The DELETE operation in this implementation is partially idempotent. Idempotency means that making the same request multiple times produces the same server state.
 
On the first successful DELETE for a given room ID, the room and all its associated sensors and readings are removed, and a `204 No Content` is returned. On any subsequent DELETE request for the same ID, the room no longer exists and a `422 Unprocessable Entity` is returned via `LinkedResourceNotFoundException`.
 
From the perspective of server state, the outcome is identical after the first call — the room is gone. In that sense, the state is idempotent. However, the HTTP response status code changes between calls (204 vs 422), which means the operation is not strictly idempotent in terms of client-observable behaviour. HTTP's idempotency guarantee applies to the server state rather than the response body, so the DELETE method is generally considered idempotent by the HTTP specification even when subsequent calls return a 404-class response.
 
---
 
### Part 3 — Sensor Operations & Linking
 
**Q5. What are the technical consequences of a client sending data in a format other than JSON to a `@Consumes(MediaType.APPLICATION_JSON)` endpoint?**
 
The `@Consumes(MediaType.APPLICATION_JSON)` annotation declares that the endpoint only accepts request bodies in `application/json` format. If a client sends data in an unsupported format, such as `text/plain` or `application/xml`, the JAX-RS runtime will reject the request before it even reaches the resource method and return an `HTTP 415 Unsupported Media Type` response.
 
This is enforced at the framework level by matching the `Content-Type` header of the incoming request against the declared `@Consumes` value. If there is no match, no method is invoked. This is important because the Jackson library, which handles deserialisation, requires JSON input to map request bodies into Java objects like `Room`, `Sensor`, and `SensorReading`. Without this annotation enforcing the format, malformed input could reach the deserialiser and cause unpredictable errors.
 
---
 
**Q6. Why is `@QueryParam` preferred over a path segment for filtering sensors by type?**
 
Using `GET /api/v1/sensors?type=CO2` with `@QueryParam` is preferred because filtering is not a resource identifier — it is a constraint applied to a collection. The path `/api/v1/sensors` identifies the sensors collection as a whole; the query parameter simply narrows the results returned.
 
A path-based design such as `/api/v1/sensors/type/CO2` implies a hierarchical resource structure, suggesting that `type` is a sub-resource of sensors, which is semantically incorrect. It also becomes unwieldy when multiple filters need to be combined (e.g., filtering by both type and status), whereas query parameters compose naturally: `?type=CO2&status=ACTIVE`.
 
Query parameters are the RESTful standard for filtering, sorting, and pagination — operations that modify how a collection is presented rather than identifying a new resource. This keeps the URL hierarchy clean and the API easier to extend.
 
---
 
### Part 4 — Deep Nesting with Sub-Resources
 
**Q7. What are the architectural benefits of the Sub-Resource Locator pattern?**
 
The Sub-Resource Locator pattern delegates the handling of nested paths to dedicated resource classes rather than placing all logic in a single large controller. In this project, `SensorResource` manages `/api/v1/sensors` and delegates the `/readings` sub-path to `SensorReadingResource` via a locator method annotated with `@Path("/{sensorId}/readings")`.
 
This separation provides several benefits. It improves code readability by keeping each class focused on a single responsibility. It enhances maintainability because changes to reading logic are isolated to `SensorReadingResource` without touching the parent class. It also supports scalability — as the API grows, new sub-resources can be added without creating a monolithic controller that becomes difficult to navigate and test. Data consistency is also maintained through this design: when a new reading is posted, `SensorReadingResource` updates the `currentValue` on the parent sensor, ensuring that data remains synchronised across the API.
 
---
 
### Part 5 — Advanced Error Handling, Exception Mapping & Logging
 
**Q8. Why is HTTP 422 more semantically accurate than 404 when a request references a non-existent linked resource?**
 
HTTP 404 Not Found signals that the requested URL or endpoint does not exist on the server. However, in the scenario where a client sends a `POST /sensors` request with a `roomId` that does not exist, the endpoint itself (`/api/v1/sensors`) is perfectly valid and reachable. The problem is not that the URL was not found — it is that the JSON payload contains a reference to a resource that cannot be resolved.
 
HTTP 422 Unprocessable Entity is more appropriate because it indicates that the server understood the request and the content type was correct, but the request body contains semantic errors that prevent it from being processed. This is precisely the situation: the syntax is valid JSON, but the logical content (the invalid `roomId`) makes the request unactionable. Using 422 gives clients a more precise signal about what went wrong, making it easier to debug and fix the request.
 
---
 
**Q9. What cybersecurity risks are associated with exposing Java stack traces to external API consumers?**
 
Exposing raw Java stack traces in API responses is a significant security risk. Stack traces reveal internal implementation details that attackers can exploit, including:
 
- **Package and class names**, which disclose the application's internal structure and naming conventions.
- **Method names and line numbers**, which can help an attacker understand the control flow and identify where errors occur.
- **Framework and library names with version numbers**, which allow attackers to look up known CVEs (Common Vulnerabilities and Exposures) for those specific versions and craft targeted exploits.
- **Internal logic**, such as SQL queries, file paths, or configuration details that may appear in exception messages.
To mitigate this, the project implements a `GlobalExceptionMapper<Throwable>` that intercepts all unhandled exceptions and returns a generic `HTTP 500 Internal Server Error` with a safe, non-descriptive message. The full exception details are logged server-side for debugging purposes, but nothing sensitive is ever returned to the client.
 
---
 
**Q10. Why is it better to use JAX-RS filters for logging rather than inserting log statements into every resource method?**
 
Logging is a cross-cutting concern — it applies to every request and response regardless of which resource is being accessed. Implementing it with JAX-RS filters, as done in the `LoggingFilter` class which implements both `ContainerRequestFilter` and `ContainerResponseFilter`, provides a single, centralised point for logging across the entire API.
 
If logging were added manually to each resource method, it would result in significant code duplication across `SensorRoomResource`, `SensorResource`, `SensorReadingResource`, and any future resources. This makes the codebase harder to maintain: if the log format needs to change, every resource method would need to be updated individually, introducing the risk of inconsistency.
 
Using a filter ensures that all requests are logged uniformly with the same format, the resource classes remain clean and focused on business logic, and adding a new endpoint automatically benefits from logging without any extra effort. This is a practical application of the separation of concerns principle and is the recommended approach for any cross-cutting behaviour such as authentication, logging, or CORS handling.
