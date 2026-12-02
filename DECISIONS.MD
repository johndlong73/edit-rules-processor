# Design Decisions

## Assumptions

### Domain & Data

1. **Age upper limit:** The Background section says "between 14 and 120," but Rule 1 only states "at least 14." I assume the upper limit of 120 applies — it's a reasonable human age cap and matches the background text.
2. **Age reference date:** Age is calculated as of the application submission date, not January 1 of the award year or the processing date. This is the simplest interpretation and consistent with real-time validation.
3. **SSN format:** Dashes are stripped, then the remainder must be exactly 9 digits. A dash may sit anywhere, including more than one in a row (`123456789`, `123-45-6789`, `12-345-6789`). Do not apply SSA-specific rules (no `000`/`666`/`9xx` area numbers). The student SSN is always checked. A spouse SSN is checked by the same rule only when a value is present. A missing spouse SSN is left to the marital-status rule. Messages never include the submitted number.
4. **Valid state codes:** Accept the 50 state abbreviations (AL–WY) plus DC. Do not include territories (PR, GU, VI, AS, MP), military addresses (AA, AE, AP), or foreign country codes. This is the most common interpretation for "US state."
5. **Negative income:** Only `studentIncome` and `parentIncome` are validated for non-negativity. The assignment sample data only includes these two fields, so I'm not applying this rule to other potential income fields.
6. **Marital status values:** The complete set is `single` and `married`, represented by the `MaritalStatus` enum. Real FAFSA includes separated, divorced, and widowed, but the assignment explicitly lists only these two. The JSON field stays a string. An unrecognized value is E007, and the other rules still run. A domain enum on the request object would make Jackson reject that value before the rules run.
7. **Spouse information required:** "Spouse information is required" means both spouse `firstName` and spouse `ssn` must be present when marital status is `married`. Missing either field triggers the marital status rule failure.
8. **Parent income of 0:** `0` is a valid provided value and is distinct from `null`/missing. A dependent student with `parentIncome: 0` passes Rule 3 (parent income is required). This reflects the real-world case of a dependent with no reported income.
9. **Household counting:** `numberInHousehold` includes the student and must be at least 1. `numberInCollege` may be 0. It cannot be negative, and it cannot exceed `numberInHousehold`. A count outside those bounds is an E005 violation on a `200` response.

### Rule Engine Behavior

10. **Collect all errors, don't stop early:** All applicable rules are evaluated against every application, even if earlier rules fail. This gives the student a complete picture of what to fix in one submission, matching the assignment's example of an invalid application that "violates multiple rules."
11. **Conditional rules skip when inapplicable:** Rules like "parent income required" (Rule 3) and "spouse info required" (Rule 7) are only evaluated when their preconditions are met (dependency status = dependent, marital status = married). When not applicable, they pass silently — the student doesn't get errors for rules that don't apply to their situation.
12. **Missing vs. invalid data, and HTTP 400:** A JSON object that parses is always evaluated, including when fields are missing. The rule that owns a field reports the gap (a missing date of birth fails E001; a missing student SSN fails E002). HTTP 400 is only for a body that cannot be read: empty, malformed JSON, or a value whose JSON type cannot bind. An unrecognized `dependencyStatus` or `maritalStatus` is a rule violation, so the other rules still run. Student and spouse names are not covered by any of the seven edits, so a missing name does not fail validation.
13. **Severity omitted from API response:** The assignment says "rules can have different severity levels (you decide how to categorize)," but severity is not included in the API response. All 7 edit rules are hard errors — every violation blocks submission. More importantly, introducing severity values into the response would be a contract-breaking change if a future non-blocking rule is added. Well-behaved clients ignore unknown fields, so `severity` can be added later without breaking existing consumers. The `valid` boolean provides the only signal: `true` means zero violations, `false` means one or more.

### API & Implementation

14. **HTTP contract:** Invalid applications return `200 OK` with validation results in the response body, not `422` or `400`. `400` is reserved for a body that cannot be parsed. A `200` with results lets downstream systems decide whether to block or warn. The response includes a `valid` boolean at the top level for quick checks. `valid` is true only when `violations` is empty.
15. **Response includes field paths:** Each violation includes the JSON field path (e.g., `studentInfo.ssn`) so a UI can highlight the specific input. This is important for the "enough information to understand what's wrong" requirement.
16. **PII handling:** SSNs are never echoed back in error messages or responses. If an SSN validation fails, the message says "SSN format is invalid" without repeating the value. This is a conservative approach appropriate for a federal data context.
17. **Language choice: Java with Spring Boot.** The team uses both Java/Spring and Python. Java provides strong type safety, compile-time checking, and Spring's ecosystem (validation, REST, SpEL) which aligns well with the rule engine design. Spring Boot makes the service easy to run and test.
18. **No persistence:** The service is stateless — it validates and returns results. Applications and results are not stored. This keeps the scope focused on the rule engine for a 2-hour assignment.
19. **90% coverage target:** JaCoCo 0.8.16 (Java 25) enforces 90% line and 90% branch coverage on `./gradlew check`. Domain types are records, so there is no Lombok generated code to exclude. The application main class is excluded from the gate.
20. **Static analysis on check:** Checkstyle 14.5.0 and SpotBugs (Gradle plugin 6.5.15, which pulls a Java 25-capable SpotBugs) fail `./gradlew check` on violations. Checkstyle uses `config/checkstyle/checkstyle.xml`, which matches the existing layout: tabs, braces at the end of the line, and `catch` / `else` / `finally` on the following line. SpotBugs runs at maximum effort and medium confidence on main and test classes.
21. **Mutation testing is separate from check:** PIT 1.30.2 (`./gradlew pitest`) mutation-tests the rules, the domain types, and `ApiExceptionHandler` using the plain unit tests. It fails below a 98% mutation score. It is not part of `check`, because each mutant reruns the tests. The Spring context tests stay on `check`. `RuleProviderConfiguration` is excluded: it is a `@Bean` factory, and the mutation run does not start Spring.
22. **Rule changes during the year:** This submission implements the Java provider only. Each rule is a `@JavaEditRule` component, active when `rules.source` is `java` (the default). `RuleProviderConfiguration` is the factory: a YAML/SpEL provider is a second bean conditioned on `rules.source=yaml`, and the Java rules stay out of that context because they carry the same condition. Complex rule changes still go through code review.

## Decisions

### AI Usage
I leaned heavily into AI for this project.  Since I was running low on Claude tokens within Cursor I used local models and the Pi coding harness for up front analysis and requirements capture.  Once I had a solid collection of foundational documents for providing model context I used Grok 4.7 within cursor for all code generation.

I chose to bootstrap the code using Spring Initializr because past experience has taught me that I can waste a lot of time and tokens if I let an agent bootstrap a Springboot project from scratch.

### Authentication

**Decision:** The API is left unsecured for this assignment. In production, this endpoint would likely be protected by OAuth 2.0 / OIDC (for user-facing flows) or an API key / mTLS (for service-to-service calls). Adding security would introduce unnecessary complexity — authentication middleware, token validation, key management — that distracts from the core deliverable. The validation logic itself is stateless and does not depend on the caller's identity, so security is an orthogonal concern.

### Service Discovery

**Decision:** This is a single-instance service for the assignment. In production, service discovery (e.g., Eureka, Consul, Kubernetes DNS) would be needed to locate instances in a scaled-out deployment. Adding it introduces unnecessary complexity — the assignment focuses on the rule engine, not infrastructure. If the service scales, a simpler approach like a load balancer with static endpoints or Kubernetes native service objects is sufficient.

### Observability

**Decision:** All three pillars (logs, metrics, traces) are implemented with minimal dependency overhead.

**Logs** — SLF4J over Spring Boot's Logback. Micrometer Tracing puts `traceId` and `spanId` on the MDC, and the console pattern prints them. Log levels: `INFO` for an incoming validation request, `DEBUG` for each rule's violation count, `WARN` when the result is invalid, `ERROR` for an unexpected exception. Logs carry rule codes and field paths. They do not carry SSNs or the request body.

**Metrics** — Spring Boot Actuator with Micrometer. `/actuator/health` and `/actuator/prometheus` are exposed. The OpenTelemetry starter also registers an OTLP meter registry that pushes to `http://localhost:4318/v1/metrics` every minute. With no collector running, that push fails and the error lands in the log. `management.otlp.metrics.export.enabled=false` turns the push off. Prometheus scrape stays on through `management.prometheus.metrics.export.enabled=true`. No custom metrics. `http.server.requests` covers latency and errors, JVM metrics cover saturation, and Spring MVC metrics cover traffic.

**Traces** — Micrometer Tracing with the OpenTelemetry bridge (`spring-boot-starter-opentelemetry`), not Brave and not a hand-wired OpenTelemetry SDK. Sampling is 1.0 so a local run records every request. The trace is the HTTP span. The validation log already carries that span's trace id and span id. A per-rule child span had no log line of its own, so the engine does not open one. A `SpanExporter` bean logs the span name, trace id, span id, and parent through SLF4J. No OTLP endpoint is configured, so nothing has to be running to collect traces. Pointing `management.opentelemetry.tracing.export.otlp.endpoint` at a collector is the production switch.

**Rationale:** Logs, metrics, and traces are all on the path a request already takes. The logging exporter shows the trace tree without a collector.

### Severity in API Response

**Decision:** The `severity` field is omitted from the API response. The assignment says "rules can have different severity levels (you decide how to categorize)," 

All 7 rules appear by my analysis to be blocking errors, so there is no severity nuance to convey at this time. More importantly, introducing new severity values into the response would be a contract-breaking change if a future non-blocking rule is added. Whereas well-behaved clients ignore unknown fields, so `severity` can be added later without breaking existing consumers.

### State Code Source of Truth

**Decision:** The 51 valid state codes (50 states + DC) are hardcoded as a `Set<String>` in the state code validation rule. The list is referenced from USPS Publication 28, the official source for US postal abbreviations.

**Rationale:**

- The list of states is stable — it hasn't changed in decades and is not expected to change.
- Hardcoding avoids the complexity of a config file or database lookup for a static list of 51 values.
- `Set.contains()` provides O(1) lookup, which is faster than any config load or DB query.
- The list is a `static final Set` on the rule class, so the codes are easy to audit and the test can assert all 51.

**Alternatives considered:**

- **Config file (YAML/properties):** Adds a file just for 51 values. The complexity doesn't justify the benefit for a static list.
- **Database lookup:** Overkill for a constant list. Adds a dependency and query overhead for no gain.
- **External API:** Unnecessary network call to a service that returns the same 51 values. Introduces a failure point for a static constant.

### Rule Provider Selection

**Decision:** `RuleProviderConfiguration` registers `JavaRuleProvider` when `rules.source` is `java` or unset. That is the only provider in this submission.

**Rationale:**

- The seven rules are `@JavaEditRule` components. The stereotype is `@Component` plus the same property condition, so a future YAML provider does not also load the Java rules.
- The engine depends on `RuleProvider`, not on the Java classes. A YAML/SpEL provider is another `@Bean` on `rules.source=yaml`.
- Provider selection is a deploy-time concern. Hot reload is not part of this submission.

**Alternatives considered:**

- **All-Java, no factory:** Simpler, but the interview extension would start by cutting the engine apart.
- **All-YAML, no Java classes:** Faster to add rules, but loses type safety and makes the coverage gate harder to meet inside this review.
- **Third-party engine:** Easy Rules was rejected. It is unmaintained, has thread-safety concerns, and its `fire()` model is action-oriented rather than validation-oriented. Drools was rejected because its complexity would put the two-hour delivery at risk.

### Arcmutate Spring plugin

**Decision:** The Arcmutate Spring plugin is not added. PIT prints a notice during `./gradlew pitest` because Spring is on the classpath and links to the [Spring support](https://docs.arcmutate.com/docs/spring.html) page. The task still passes.

**Rationale:**

- The plugin is licensed. It needs an `arcmutate-licence.txt` at the project root.
- It clears the Spring context after each test so a cached context cannot hide a mutant, and it can delete annotations such as `@NotEmpty`, `@PreAuthorize`, and `@ResponseStatus`. `pitest` runs the plain unit tests. The mutated rules are ordinary Java, with no Bean Validation or security annotations.
- Arcmutate's own guidance is to prefer those plain tests. The Spring context tests stay on `check`.
- `RuleProviderConfiguration` is excluded from the mutation set. Its only mutant is a null return from the `@Bean` method, and that method runs when Spring starts.

### Performance & Scalability

Without clear performance target specifications I elected to make a very light weight solution that will perform well.  For example, State lookups used to validate state codes performs in O(1) time.  Rule iteration runs in O(n) time.

Should the number of rules increase to the point where performance is impacted I would likely consider a distributed asynchronous solution.  In this imagined scenario, rules would run asynchronously in parallel across multiple processors.  The results would be collected before returning them to the user.

Even so, the solution implemented here can easily scale vertically by adding RAM and CPU, or horizontally by adding more instances to a cluster.

### Container image

**Decision:** `./gradlew bootBuildImage` builds an OCI image with Paketo buildpacks and loads it into the local Docker daemon as `edit-rules-processor:0.0.1-SNAPSHOT`. `BP_JVM_VERSION=25` selects the runtime. The task is not part of `check` or `build`, and it does not publish to a registry.

**Rationale:** The Spring Boot plugin already owns this task. Paketo supplies the JVM, a non-root user, and the image layers. The only new requirement is a local Docker daemon.

**Alternatives considered:**
- **Dockerfile:** Use this if the base image must be a company-approved one, or if the network cannot pull Paketo from ghcr.io.
- **Jib:** Use this when a later CI job must push to a registry without a Docker daemon.

**Note:**
I judge the containerization illustrated in this project to be demo quality only.  It would likely need some rework and definitely need gaps filled in order to deploy this in a cloud environment.  It does however start and handle requests in my local podman environment.

### CICD & IAC
Continuous Integration and Deployment (CICD) and Infrastructure as Code (AIC) are not implemented in this project due to time constraints.  If needed for demonstration purposes I would strongly consider using LocalStack for AWS cloud emulation along with CloudFormation or Terraform/Tofu for AIC.

## Time spent

Fill in before submission: approximately 2.5 hours

