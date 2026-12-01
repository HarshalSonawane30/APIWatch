# APIWatch security review and interview guide

## Security review

### Controls present in the current code

- JWT authentication is required on protected routes; expired or invalid JWTs
  do not establish an authenticated principal.
- Admin endpoints use role checks. New registrations receive the `DEVELOPER`
  role, and admin operations require `ADMIN`.
- Monitored API lookups for user operations include both the API ID and the
  authenticated user's email. A cross-user lookup is returned as not found.
- Passwords are encoded with BCrypt. API authentication secrets use
  AES-GCM, and request header/body configuration is encrypted before storage.
  Existing unencrypted request headers and bodies are re-encrypted when their
  API is next checked; previously stored data remains plaintext until then.
- Monitoring HTTP redirects are disabled. The URL validator allows HTTP(S),
  limits ports, rejects URL credentials, and blocks local/private and additional
  non-global address ranges.
- The scheduler submits checks to a fixed-size executor with a bounded queue;
  saturation defers checks instead of creating an unbounded number of threads.
- Security headers deny framing, disable MIME sniffing, and apply a restrictive
  CSP to backend responses. Configure CORS with exact frontend origins in
  `CORS_ALLOWED_ORIGINS`.

### Limits to address before public production use

- DNS validation and the HTTP client's later DNS lookup are separate. DNS
  rebinding can still route a request to an internal address. Enforce outbound
  network restrictions with a firewall or egress proxy as well.
- The legacy plaintext migration happens on an API's next check, not as a
  database-wide one-time migration. Rotate the encryption key only with a
  planned re-encryption process.
- The API currently reports connection and response failures, but in-memory
  scheduler timing and alert cooldown state are not shared across replicas.
- Load-test only against an isolated APIWatch deployment and test account.
  Example k6 thresholds are starting targets, not service-level guarantees.

### Security regression coverage

The Spring integration tests cover missing, invalid and expired JWTs,
developer access to an admin operation, and response security headers. Existing
service tests cover cross-user read/update/delete ownership. URL security tests
cover loopback, metadata, CGNAT, IPv6 unique-local ranges, unsupported schemes,
URL credentials and disallowed ports.

## Architecture

```mermaid
flowchart LR
    Browser[React and Vite client] -->|HTTPS and JWT| Security[Spring Security]
    Security --> Controllers[REST controllers]
    Controllers --> Services[Application services]
    Services --> Oracle[(Oracle via JPA and Hibernate)]
    Scheduler[Scheduled due-API scan] --> BoundedPool[Bounded check executor]
    BoundedPool --> Monitor[Monitoring service]
    Services --> Monitor
    Monitor --> URLPolicy[URL and request validation]
    URLPolicy --> Target[Monitored HTTP APIs]
    Monitor --> Oracle
    Monitor --> Incidents[Incident service]
    Incidents --> Oracle
    Monitor --> Mail[Email alert service]
```

The repository's Vite frontend is currently the starter application; its
production URL configuration exists, but the starter screen is not yet wired
to the backend dashboard or API-management endpoints.

## Monitoring request lifecycle

1. A user registers an API. The service validates input and stores configuration
   with the user's ownership. Sensitive authentication credentials and
   configured request headers/bodies are encrypted at rest.
2. The scheduler fetches active APIs with owners, checks its in-memory due time,
   and submits eligible checks to the bounded executor. Manual checks use the
   same monitoring service.
3. The service verifies ownership for manual checks, validates the destination
   URL and request configuration, then sends the configured method, headers,
   credentials, body and timeout through Java `HttpClient`.
4. Elapsed time is measured with `System.nanoTime()` around the outbound request
   flow. The service evaluates HTTP status and configured body/JSON/latency
   rules, then persists the result in Oracle.
5. The incident service updates incident state using consecutive-failure
   thresholds. Email alerts are sent according to API and user preferences;
   recovery can send a recovery notification.
6. History, health and analytics endpoints read the saved Oracle records and
   return response DTOs scoped to the authenticated user.

## Interview revision

1. **Why Spring Boot?** It provides dependency injection, REST support,
   scheduling, validation, security integration and JPA with a conventional
   application structure.
2. **What does JWT do?** It carries a signed identity claim so the stateless API
   can authenticate requests without a server-side session. Authorization still
   checks roles and resource ownership.
3. **Why Oracle?** It is the project's relational store for users, monitored
   APIs, check results, incidents and audit-related records.
4. **What does Hibernate do?** It maps Java entities to relational tables and
   implements repository operations through JPA.
5. **How does monitoring work?** A scheduler selects due active APIs, while a
   shared service validates and sends HTTP requests, evaluates responses, and
   persists check results.
6. **How is uptime calculated?** Successful checks divided by all recorded
   checks, multiplied by 100. With no checks, uptime is zero.
7. **Why BCrypt?** It is a password hashing function designed to make offline
   password guessing more expensive; passwords are never stored reversibly.
8. **What is dependency injection?** Spring supplies service dependencies,
   repositories and infrastructure components instead of classes constructing
   them directly.
9. **Why a scheduler?** It triggers checks automatically at configured
   intervals rather than requiring a user to call the check endpoint.
10. **How is cross-user access prevented?** Ownership is part of the repository
    lookup predicate, so a guessed API ID alone is insufficient.
11. **Why DTOs?** DTOs define the public response shape and keep persistence
    entities and sensitive fields out of API responses.
12. **What was a key engineering challenge?** Safely supporting arbitrary
    monitored destinations required URL validation, disabled redirects,
    credential protection, timeouts, bounded retries and bounded scheduler
    concurrency; network egress restrictions are still needed against DNS
    rebinding.

## Three final concepts

- **N+1 query problem:** Loading a collection and then issuing another query for
  each row. Entity graphs or batched/database-side queries can reduce it.
- **Ownership checks with JWT:** A valid JWT proves who made the request; it
  does not prove that a requested API belongs to that user.
- **Availability vs reliability:** Availability describes whether a service is
  reachable at a point or over a period. Reliability describes the likelihood
  that it continues to perform correctly over time.
