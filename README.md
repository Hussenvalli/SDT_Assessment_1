# Mashreq Audit Library

Lightweight Spring Boot audit starter that lets developers add auditing with only:

```java
@Auditable(action = "CREATE_PAYMENT")
public PaymentResponse pay(PaymentRequest req) { ... }
```

## What is implemented
- Custom annotation `@Auditable(action = "...")`
- AOP interception for annotated methods
- Captures method name, input args, response or exception message
- Captures start time and execution duration
- Sends `POST /audit` JSON payload to external service via `RestTemplate`
- Failure-safe audit dispatch: logs warning, never breaks business flow
- Spring Boot auto-configuration for plug-and-play integration

## Project structure
- `audit-library/`: reusable library
- `sample-app/`: demo app and mock audit endpoint

## SOLID in sample app
- Interface Segregation Principle (ISP):
  - `PaymentCommandService` for write operations
  - `PaymentQueryService` for read operations
  - `PaymentService` composes both interfaces
- Dependency Inversion Principle (DIP):
  - Controller depends on `PaymentService` abstraction
  - Concrete logic is in `PaymentServiceImpl`
- Thread safety:
  - In-memory store uses `ConcurrentHashMap`

## Requirement coverage
1. Annotation support
- `@Auditable` implemented in `audit-library`
- Usable on controller or service methods

2. Method interception behavior
- Around advice records start time and duration
- Captures input parameters, response, and exception message
- Sends an `AuditEvent` in `finally` block

3. External audit microservice client
- `AuditClient` performs `POST` to configured `audit.service-url`
- Technology chosen: `RestTemplate`

4. Failure resilience
- `AuditClient` catches outbound failures and logs `WARN`
- No exception is propagated to caller

5. Developer experience
- Auto-configured beans (aspect + client + rest template)
- App developers only add annotation and property
- `@Auditable` is applied on service implementation methods for reliable AOP interception

## Configuration
Set the external audit endpoint in the consuming application:

```properties
audit.service-url=http://localhost:8081/audit
```

Default if not set:

```properties
audit.service-url=http://localhost:8081/audit
```

## Build and run
Prerequisites:
- Java 17
- Maven 3.8+

From repository root:

```bash
mvn clean package
```

Run sample app:

```bash
java -jar sample-app/target/sample-app-1.0.0.jar
```

Invoke demo APIs:

```bash
curl -X POST http://localhost:8082/api/v1/payments \
  -H "Content-Type: application/json" \
  -d '{"amount":100.50,"currency":"AED","beneficiaryAccount":"BEN-123"}'

curl http://localhost:8082/api/v1/payments/{paymentId}
curl -X PUT http://localhost:8082/api/v1/payments/{paymentId} \
  -H "Content-Type: application/json" \
  -d '{"amount":120.00,"currency":"AED","beneficiaryAccount":"BEN-999"}'
curl -X DELETE http://localhost:8082/api/v1/payments/{paymentId}
```

Expected behavior:
- Business response is returned with structured JSON and HTTP status code
- Sample mock `/audit` endpoint receives audit payload
- If audit endpoint is unavailable, app still returns business response and logs a warning

## Sample API standardization
- Resource path: `/api/v1/payments`
- HTTP verbs: `POST`, `GET`, `PUT`, `DELETE`
- Input validation: Bean Validation annotations on request DTO
- Responses: `ResponseEntity` with proper status codes
  - `201 Created` for create
  - `200 OK` for read/update
  - `204 No Content` for delete
  - `400 Bad Request` for validation failures
  - `404 Not Found` for missing payment id

## Testing
- Unit tests for aspect and HTTP client
- Integration tests in `sample-app` use `MockMvc`
- End-to-end CRUD + audit verification
- Audit resilience test verifies business success even when audit service is down

Run all tests:

```bash
mvn test
```

## Spring Boot best practices used
- Auto-configuration via `AutoConfiguration.imports`
- Externalized configuration with `@ConfigurationProperties`
- `@ConditionalOnMissingBean` for customizability in consuming apps
- Aspect-based cross-cutting concern isolation

## Notes on code quality
- Single-responsibility classes (annotation, aspect, client, config, model)
- Failure paths explicitly tested
- Minimal app-side boilerplate for maintainability
