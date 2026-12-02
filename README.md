# FAFSA Edit Rule Processor

Stateless service that validates a FAFSA application against seven edit rules and returns every violation.

`POST /api/v1/applications/validate`

A body that parses returns `200` with `{ "valid", "violations" }`. `400` is only for JSON that cannot be read. `500` is an unexpected failure and does not echo the request.

## Requirements

- Java 25. The Gradle toolchain selects it.
- No database.
- A local Docker daemon is required only for `./gradlew bootBuildImage`.

## Test

```bash
./gradlew test
./gradlew check
./gradlew pitest
./gradlew integrationTest
```

`check` runs Checkstyle, SpotBugs, the tests, and the JaCoCo gate: 90% line coverage and 90% branch coverage.

`integrationTest` runs the Cucumber scenarios against a live server. It is not part of `check` or `pitest`.

`pitest` is separate. It mutation-tests the rules, the domain types, and `ApiExceptionHandler` with the plain unit tests, and fails if the mutation score drops below 98%. `RuleProviderConfiguration` is outside that set. The HTML report is `build/reports/pitest/index.html`.

## Run

```bash
./gradlew bootRun
```

The service listens on port 8080.

Build an image and load it into the local Docker repo:

```bash
./gradlew bootBuildImage
```

The image is `edit-rules-processor:0.0.1-SNAPSHOT`. Paketo buildpacks supply Java 25, and the process runs as a non-root user. This task is not part of `check` or `build`. The first run downloads the builder and run images. ECS can use `GET /actuator/health`.

Valid application:

```bash
curl -s -X POST http://localhost:8080/api/v1/applications/validate \
  -H 'Content-Type: application/json' \
  -d '{
    "studentInfo": {
      "firstName": "Jane",
      "lastName": "Smith",
      "ssn": "123-45-6789",
      "dateOfBirth": "2003-05-15"
    },
    "dependencyStatus": "dependent",
    "maritalStatus": "single",
    "household": { "numberInHousehold": 4, "numberInCollege": 1 },
    "income": { "studentIncome": 5000, "parentIncome": 65000 },
    "stateOfResidence": "CA"
  }'
```

Invalid application from the assignment. On a clock set to 2026-12-01 this returns E001 through E007:

```bash
curl -s -X POST http://localhost:8080/api/v1/applications/validate \
  -H 'Content-Type: application/json' \
  -d '{
    "studentInfo": {
      "firstName": "John",
      "lastName": "Doe",
      "ssn": "invalid",
      "dateOfBirth": "2015-01-01"
    },
    "dependencyStatus": "dependent",
    "maritalStatus": "married",
    "household": { "numberInHousehold": 2, "numberInCollege": 5 },
    "income": { "studentIncome": -1000 },
    "stateOfResidence": "XX"
  }'
```

Age uses the UTC date of the request, so a date of birth in 2015 stops failing E001 once the student turns 14.

Shell scripts in `bin` send these requests to `http://localhost:8080`, so the service has to be running first.

- `bin/validate-valid.sh` posts the Jane Smith application. Every rule passes.
- `bin/validate-invalid.sh` posts the John Doe application from the assignment. It reports E001 through E007.
- `bin/validate-bad-json.sh` posts a body that is not JSON and gets a 400.

## Operations

| URL | Purpose |
| --- | --- |
| `GET /actuator/health` | Liveness |
| `GET /actuator/prometheus` | Micrometer metrics |
| `GET /v3/api-docs` | Generated OpenAPI document |
| `GET /swagger-ui/index.html` | Swagger UI |

Rules come from the Java provider (`rules.source=java`). A request is one span, the HTTP span, and that span is written to the log. No trace collector is required.

Set the rules logger to DEBUG to see a line per rule:

```properties
logging.level.com.gdit.applications.editrules.rules.EditRuleEngine=DEBUG
```

## Rules

| Code | Check |
| --- | --- |
| E001 | Age is 14 through 120, using UTC on the request date |
| E002 | Dashes are stripped from the student SSN, then exactly 9 digits must remain. A present spouse SSN is checked the same way |
| E003 | Dependent students have parent income. `0` counts as provided |
| E004 | Student income is present and not negative. A present parent income is not negative |
| E005 | Household is at least 1. College is 0 or more and does not exceed the household |
| E006 | State is one of the 50 states or DC, uppercase |
| E007 | Marital status is `single` or `married`. Married requires spouse first name and SSN |

The checked-in contract is [openapi.yaml](openapi.yaml). Design notes are in [DECISIONS.MD](DECISIONS.MD).
