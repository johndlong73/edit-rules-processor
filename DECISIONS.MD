# Design Decisions

## Assumptions

### Domain & Data

1. **Age upper limit:** The Background section says "between 14 and 120," but Rule 1 only states "at least 14." I assume the upper limit of 120 applies — it's a reasonable human age cap and matches the background text.

2. **Age reference date:** Age is calculated as of the application submission date, not January 1 of the award year or the processing date. This is the simplest interpretation and consistent with real-time validation.

3. **SSN format:** Accept 9 digits, optionally with dashes (e.g., `123-45-6789`). Strip dashes before validation. Do not apply SSA-specific rules (no `000`/`666`/`9xx` area numbers) — the assignment only asks for "9 digits" format. The spouse SSN goes through the same rule.

4. **Valid state codes:** Accept the 50 state abbreviations (AL–WY) plus DC. Do not include territories (PR, GU, VI, AS, MP), military addresses (AA, AE, AP), or foreign country codes. This is the most common interpretation for "US state."

5. **Negative income:** Only `studentIncome` and `parentIncome` are validated for non-negativity. The assignment sample data only includes these two fields, so I'm not applying this rule to other potential income fields.

6. **Marital status values:** The complete set is `single` and `married`. Real FAFSA includes separated, divorced, and widowed, but the assignment explicitly lists only these two. If other values arrive, the marital status rule (Rule 7) would fail since it's not a recognized enum value.

7. **Spouse information required:** "Spouse information is required" means both spouse `firstName` and spouse `ssn` must be present when marital status is `married`. Missing either field triggers the marital status rule failure.

8. **Parent income of 0:** `0` is a valid provided value and is distinct from `null`/missing. A dependent student with `parentIncome: 0` passes Rule 3 (parent income is required). This reflects the real-world case of a dependent with no reported income.

9. **Household counting:** `numberInHousehold` includes the student. `numberInCollege` must be ≥ 1 when > 0, and must never exceed `numberInHousehold`.

### Rule Engine Behavior

10. **Collect all errors, don't stop early:** All applicable rules are evaluated against every application, even if earlier rules fail. This gives the student a complete picture of what to fix in one submission, matching the assignment's example of an invalid application that "violates multiple rules."

11. **Conditional rules skip when inapplicable:** Rules like "parent income required" (Rule 3) and "spouse info required" (Rule 7) are only evaluated when their preconditions are met (dependency status = dependent, marital status = married). When not applicable, they pass silently — the student doesn't get errors for rules that don't apply to their situation.

12. **Missing vs. invalid data:** If a required field is missing entirely (e.g., no `dateOfBirth`), the rule that depends on it (age check) fails with a message indicating the field is required. Later rules that also depend on that field are skipped to avoid duplicate errors. For example, if DOB is missing, the age rule fails, but no other rule tries to parse the missing date.

13. **Severity omitted from API response:** The assignment says "rules can have different severity levels (you decide how to categorize)," but severity is not included in the API response. All 7 edit rules are hard errors — every violation blocks submission. More importantly, introducing severity values into the response would be a contract-breaking change if a future non-blocking rule is added. Well-behaved clients ignore unknown fields, so `severity` can be added later without breaking existing consumers. The `valid` boolean provides the only signal: `true` means zero violations, `false` means one or more.

### API & Implementation

14. **HTTP contract:** Invalid applications return `200 OK` with validation results in the response body, not `422`. The assignment says "return validation results" and shows an example response structure with pass/fail per rule. A `200` with results lets downstream systems decide whether to block or warn. The response includes a `valid` boolean at the top level for quick checks.

15. **Response includes field paths:** Each violation includes the JSON field path (e.g., `studentInfo.ssn`) so a UI can highlight the specific input. This is important for the "enough information to understand what's wrong" requirement.

16. **PII handling:** SSNs are never echoed back in error messages or responses. If an SSN validation fails, the message says "SSN format is invalid" without repeating the value. This is a conservative approach appropriate for a federal data context.

17. **Language choice: Java with Spring Boot.** The team uses both Java/Spring and Python. Java provides strong type safety, compile-time checking, and Spring's ecosystem (validation, REST, SpEL) which aligns well with the rule engine design. Spring Boot makes the service easy to run and test.

18. **No persistence:** The service is stateless — it validates and returns results. Applications and results are not stored. This keeps the scope focused on the rule engine for a 2-hour assignment.

19. **90% coverage target:** JaCoCo plugin configured with `check` goal enforcing 90% line and 90% branch coverage. Generated code (Lombok) is excluded via `lombok.config`.

20. **Rule changes during the year:** Rules are primarily defined as Java `@Component` classes (type-safe, easy to test). YAML-backed SpEL rules are supported for non-engineers to make simple changes without a code deploy. Complex rule changes go through the normal code review and deploy process.

## Decisions

### Authentication

**Decision:** The API is left unsecured for this assignment. In production, this endpoint would be protected by OAuth 2.0 / OIDC (for user-facing flows) or an API key / mTLS (for service-to-service calls). Adding security would introduce unnecessary complexity — authentication middleware, token validation, key management — that distracts from the core deliverable. The validation logic itself is stateless and does not depend on the caller's identity, so security is an orthogonal concern.

### Service Discovery

**Decision:** This is a single-instance service for the assignment. In production, service discovery (e.g., Eureka, Consul, Kubernetes DNS) would be needed to locate instances in a scaled-out deployment. Adding it introduces unnecessary complexity — the assignment focuses on the rule engine, not infrastructure. If the service scales, a simpler approach like a load balancer with static endpoints or Kubernetes native service objects is sufficient.

### Observability

**Decision:** All three pillars (logs, metrics, traces) are implemented with minimal dependency overhead.

**Logs** — SLF4J via Spring Boot's auto-configured `java.util.logging` bridge. Structured log lines with a `traceId` MDC field added by a `OncePerRequestFilter`. Log levels: `INFO` for incoming requests, `DEBUG` for per-rule evaluation results, `WARN` for validation failures, `ERROR` for unexpected exceptions. No PII in logs (SSNs are masked or excluded).

**Metrics** — Spring Boot Actuator with Micrometer. Exposes `/actuator/prometheus` with built-in JVM, HTTP, and Spring MVC metrics covering the Golden Signals (latency, traffic, errors, saturation). No custom metrics — the built-in `http.server.requests` covers latency and error rates, JVM metrics cover saturation, and Spring MVC metrics cover traffic volume.

**Traces** — OpenTelemetry SDK with a console exporter (no aggregator). Generates a `traceId` and `spanId` per request. Creates a root span for the validation endpoint and child spans for each rule evaluation. The console exporter writes spans to stdout so they are inspectable during development without requiring Jaeger, Zipkin, or any external backend. In production, switching to a real exporter is a one-line config change.

**Rationale:** All three pillars demonstrate production readiness with minimal dependency overhead. The console exporter for traces is the key — it proves the tracing architecture works without adding infrastructure complexity to the assignment.

### Severity in API Response

**Decision:** The `severity` field is omitted from the API response. The assignment says "rules can have different severity levels (you decide how to categorize)," but that's an internal implementation detail — not a contract requirement. All 7 rules are hard errors, so there is no severity nuance to convey. More importantly, introducing severity values into the response would be a contract-breaking change if a future non-blocking rule is added. Well-behaved clients ignore unknown fields, so `severity` can be added later without breaking existing consumers.

### State Code Source of Truth

**Decision:** The 51 valid state codes (50 states + DC) are hardcoded as a `Set<String>` in the state code validation rule. The list is referenced from USPS Publication 28, the official source for US postal abbreviations.

**Rationale:**
- The list of states is stable — it hasn't changed in decades and is not expected to change.
- Hardcoding avoids the complexity of a config file or database lookup for a static list of 51 values.
- `Set.contains()` provides O(1) lookup, which is faster than any config load or DB query.
- The list is defined as a `private static final Set` in the rule class, making it easy to audit and test.

**Alternatives considered:**
- **Config file (YAML/properties):** Adds a file just for 51 values. The complexity doesn't justify the benefit for a static list.
- **Database lookup:** Overkill for a constant list. Adds a dependency and query overhead for no gain.
- **External API:** Unnecessary network call to a service that returns the same 51 values. Introduces a failure point for a static constant.

### Rule Provider Selection

**Decision:** Use a factory bean that creates the rule provider based on a configuration property (`rules.source: java` or `yaml`).

**Rationale:**
- Rules are defined as Java `@Component` classes by default — type-safe, easy to test, straightforward to add new rules.
- YAML-backed SpEL rules are supported via the same factory, allowing non-engineers to edit rules without code changes.
- Provider selection is a compile-time / deploy-time concern. Hot-reload (runtime switching) is a separate concern not required for this submission but easy to add later via a router bean with `AtomicReference`.

**Alternatives considered:**
- **All-Java, no factory:** Simpler, but harder to swap providers later.
- **All-YAML, no Java classes:** Faster to add rules, but loses type safety and makes coverage harder to measure.
- **Third-party engine:** I briefly considered some open source libraries
    - Easy Rules - Rejected — unmaintained, thread-safety concerns, and the engine's `fire()` model is action-oriented, not validation-oriented making it a poor fit.
    - Drools - Rejected - High complexity would jeopardize delivery schedule for this assignment.  

**Reference:** See `RULES_ENGINE_EVALUATION.md` for the full analysis.
