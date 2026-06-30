# Coupon Service

A production-grade coupon management REST API built as a backend exercise. The service lets administrators create coupons (with a country restriction and a maximum-use cap) and lets end users redeem them. Codes are treated case-insensitively; redemptions are first-come-first-served up to the cap; each user can redeem a given coupon only once; and the caller's country is determined automatically from their IP address.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 25 |
| Framework | Spring Boot 3.5.16 (Web, Data JPA, Validation, Actuator) |
| Database | PostgreSQL 16 |
| Schema migrations | Flyway |
| API docs | springdoc-openapi 2.8.17 (Swagger UI) |
| HTTP client | Spring `RestClient` (GeoIP) |
| Testing | JUnit 5, Mockito, AssertJ, WireMock 3.10.0, Testcontainers (postgresql) |

---

## Architecture

The service follows **hexagonal (ports-and-adapters) architecture**. The domain and application core are completely isolated from infrastructure concerns; all I/O crosses the boundary through interfaces (ports).

```
src/main/java/api/empik/coupon/
├── domain/
│   ├── model/          # Pure domain types: Coupon, CouponCode, CountryCode, UserId, Redemption
│   └── exception/      # Domain exceptions (CouponNotFoundException, CouponExhaustedException, …)
├── application/
│   ├── port/
│   │   ├── in/         # Inbound ports (use-case interfaces): CreateCouponUseCase, RedeemCouponUseCase
│   │   └── out/        # Outbound ports: CouponRepository, RedemptionRepository, GeoIpProvider
│   └── service/        # Use-case implementations: CreateCouponService, RedeemCouponService
├── adapter/
│   ├── in/
│   │   └── web/        # HTTP inbound: CouponController, ApiExceptionHandler, ClientIpResolver, DTOs
│   └── out/
│       ├── persistence/ # JPA outbound: CouponPersistenceAdapter, SpringDataCouponRepository, entities
│       └── geoip/       # GeoIP outbound: IpApiGeoIpAdapter (ip-api.com)
└── config/             # Spring configuration beans (RestClient, GeoIpProperties)
```

**Dependency rule:** the `domain` and `application` packages have zero imports from `adapter` or Spring. They only reference Java SE and each other. Adapters depend on ports; ports never depend on adapters.

**Why ports/adapters?** Each piece of infrastructure (PostgreSQL, ip-api.com, the HTTP transport) can be replaced or stubbed without touching the domain logic. In tests this is exploited directly: the GeoIP adapter is swapped for a Mockito mock in every integration test, and the persistence adapters run against a real Postgres instance launched by Testcontainers.

---

## Key Design Decisions

### CQRS — command/query separation

The service makes the command/query split explicit at the port level.

**Command side** (`application.port.in.command`): `CreateCouponUseCase` and `RedeemCouponUseCase` mutate state through the `Coupon` aggregate and the write-side `CouponRepository`. Every mutating flow loads the full aggregate, enforces domain invariants, and persists changes through the write port.

**Query side** (`application.port.in.query`): `GetCouponUseCase` returns a `CouponSummary` read model, served by `CouponReadModelRepository`. The read adapter (`CouponReadModelAdapter`) uses a JPQL constructor-expression projection that reads straight from the table — the `Coupon` aggregate is never materialized. `remainingUses` (`maxUses - currentUses`) is derived on the read path, eliminating a redundant stored field.

**Why?** Reads and writes have different shapes and different consistency needs. The write model is focused on invariants (cap enforcement, per-user uniqueness); the read model is cheap, denormalized, and tailored for consumption. Keeping them separate also creates an explicit seam: the read side can later move to its own read store or cache without touching any command-side code.

### 1. Case-insensitive codes — centralized in `CouponCode`

`CouponCode.of(String)` trims and lower-cases the raw input at construction time (using `Locale.ROOT` for locale-safety). The normalized value is what gets stored and compared, so `SUMMER20`, `summer20`, and `Summer20` all map to the same coupon. No caller or adapter needs to remember to normalize; the value object enforces it universally.

### 2. Concurrency — atomic conditional UPDATE, single transaction

The redeem flow runs inside a single `@Transactional` method in `RedeemCouponService`. The ordering is deliberate:

1. **INSERT the redemption row first** — the `(coupon_id, user_id)` unique constraint (`uq_redemption_coupon_user`) rejects a second attempt by the same user and throws `AlreadyRedeemedException`. Because this happens *before* the global counter is touched, a duplicate attempt rolls back the whole transaction and consumes no slot.

2. **Atomically increment the global counter** — a single JPQL `UPDATE`:
   ```sql
   UPDATE coupon
      SET current_uses = current_uses + 1
    WHERE code = :code
      AND current_uses < max_uses
   ```
   If the coupon is already at capacity the UPDATE touches 0 rows; the adapter returns `false`, the service throws `CouponExhaustedException`, and the transaction rolls back (including the redemption just inserted). If the UPDATE touches 1 row the slot is claimed atomically.

**Why this beats the alternatives:**

- **Optimistic locking (`@Version`)** — requires a read, then a write with version check, and retries when collisions occur. Under high concurrency this produces O(n²) retry storms, and the "last writer wins" semantics still need explicit slot counting.
- **Pessimistic locking (`SELECT … FOR UPDATE`)** — serializes all redeemers behind a row lock, eliminating concurrency entirely and creating a potential hot-spot.
- **This approach** — no locks, no retries. The database atomically ensures `current_uses < max_uses` at write time. The unique constraint guarantees one-per-user without any application-level check. The DB-enforced `CHECK (current_uses <= max_uses)` acts as a final safety net.

### 3. GeoIP behind a port — `GeoIpProvider`

The `GeoIpProvider` outbound port has a single method: `resolveCountry(String ipAddress) → CountryCode`. The production adapter (`IpApiGeoIpAdapter`) calls `ip-api.com/json/{ip}` using a configured `RestClient`. Any network failure, non-success response, or missing `countryCode` field throws `GeoIpResolutionException`, which the exception handler maps to HTTP 502 with reason code `GEOIP_UNAVAILABLE`. Swapping the provider (e.g. to a paid MaxMind adapter) requires only a new `@Component` that implements the port; no use-case code changes.

### 4. RFC 7807 error model

All errors are returned as `application/problem+json` (Spring's `ProblemDetail`) with a machine-readable `reason` property. This lets API clients branch on the reason code without parsing free-text messages.

| `reason` | HTTP Status | Trigger |
|---|---|---|
| `COUPON_NOT_FOUND` | 404 | Code does not exist |
| `COUPON_EXHAUSTED` | 409 | All uses consumed |
| `ALREADY_REDEEMED` | 409 | Same user, same coupon |
| `COUNTRY_NOT_ALLOWED` | 403 | Caller's country does not match the coupon's restriction |
| `COUPON_ALREADY_EXISTS` | 409 | Create request with a duplicate code |
| `VALIDATION_ERROR` | 400 | Bean-validation failure or invalid argument |
| `GEOIP_UNAVAILABLE` | 502 | GeoIP lookup failed |

---

## Running Locally

### Prerequisites

- Docker (for PostgreSQL)
- Java 25 JDK

### Steps

```bash
# 1. Start PostgreSQL
docker compose up -d

# 2. Run the service (default env vars connect to the local container)
./mvnw spring-boot:run
```

### Environment Variables

| Variable | Default | Description |
|---|---|---|
| `DB_URL` | `jdbc:postgresql://localhost:5432/coupons` | JDBC URL for PostgreSQL |
| `DB_USERNAME` | `coupons` | Database username |
| `DB_PASSWORD` | `coupons` | Database password |
| `GEOIP_BASE_URL` | `http://ip-api.com` | Base URL for the GeoIP provider |

### Swagger UI

Navigate to [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html) once the service is running.

### Actuator

Health probe: `GET /actuator/health` — useful for liveness/readiness checks in container orchestration.

---

## API

### Create a coupon

```bash
curl -s -X POST http://localhost:8080/api/v1/coupons \
  -H 'Content-Type: application/json' \
  -d '{"code": "SUMMER20", "maxUses": 100, "country": "PL"}' | jq .
```

**201 Created** — Location header points to the new resource.

```json
{
  "id": 1,
  "code": "summer20",
  "createdAt": "2025-06-30T10:00:00Z",
  "maxUses": 100,
  "currentUses": 0,
  "country": "PL"
}
```

### Get a coupon summary

```bash
curl -s http://localhost:8080/api/v1/coupons/SUMMER20 | jq .
```

**200 OK**

```json
{
  "code": "summer20",
  "createdAt": "2025-06-30T10:00:00Z",
  "maxUses": 100,
  "currentUses": 3,
  "remainingUses": 97,
  "country": "PL"
}
```

**404 Not Found** — when the code does not exist:

```json
{
  "type": "about:blank",
  "title": "Not Found",
  "status": 404,
  "detail": "Coupon not found: ghost",
  "reason": "COUPON_NOT_FOUND"
}
```

### Redeem a coupon

```bash
curl -s -X POST http://localhost:8080/api/v1/coupons/redeem \
  -H 'Content-Type: application/json' \
  -d '{"code": "SUMMER20", "userId": "user-42"}' | jq .
```

**200 OK**

```json
{
  "code": "summer20",
  "userId": "user-42",
  "country": "PL",
  "redeemedAt": "2025-06-30T10:05:00Z",
  "remainingUses": 99
}
```

### Error response example

```bash
curl -s -X POST http://localhost:8080/api/v1/coupons/redeem \
  -H 'Content-Type: application/json' \
  -d '{"code": "SUMMER20", "userId": "user-42"}' | jq .
```

**409 Conflict** (same user tries to redeem again)

```json
{
  "type": "about:blank",
  "title": "Conflict",
  "status": 409,
  "detail": "Coupon summer20 already redeemed by user-42",
  "reason": "ALREADY_REDEEMED"
}
```

---

## Testing

```bash
./mvnw test
```

**Docker is required.** Integration and concurrency tests spin up a real PostgreSQL container via Testcontainers (`postgres:16-alpine`). Make sure the Docker daemon is running before executing the test suite.

### Test coverage summary

- **Unit tests** — domain model rules (`CouponCode`, `CouponTest`, `CountryCode`, `UserId`), service logic with mocked ports (`CreateCouponServiceTest`, `RedeemCouponServiceTest`), web-layer slices (`CouponControllerTest`), GeoIP adapter with WireMock (`IpApiGeoIpAdapterTest`), persistence adapter (`CouponPersistenceAdapterTest`).
- **Integration tests** — full Spring context with Testcontainers Postgres: end-to-end API happy and error paths (`CouponApiIntegrationTest`), and a dedicated concurrency proof (`RedeemConcurrencyIntegrationTest`).

### Concurrency test

`RedeemConcurrencyIntegrationTest.exactlyMaxUsesSucceedUnderConcurrency` creates a coupon with `maxUses = 50` and fires 200 concurrent redeem requests (32 threads, a `CountDownLatch` to synchronize the start) from 200 distinct users. After all futures complete it asserts:

- Exactly 50 requests succeeded.
- Exactly 150 threw `CouponExhaustedException`.
- `current_uses` in the database is exactly 50.

This proves that the `UPDATE … WHERE current_uses < max_uses` approach is race-free: no over-counts, no lost updates, no slots consumed by failing attempts.

A second test (`sameUserCanRedeemOnlyOnce`) verifies that a duplicate redemption by the same user throws `AlreadyRedeemedException` and does not increment `current_uses`.

---

## Scalability Notes

- **Stateless service** — no in-process session or cache; any number of instances can run behind a load balancer without sticky sessions.
- **DB-enforced invariants** — the `UPDATE … WHERE current_uses < max_uses` is a single atomic SQL statement; the `CHECK (current_uses <= max_uses)` and unique constraints are enforced by PostgreSQL regardless of how many application nodes are running. Correctness does not rely on application-level synchronization.
- **Horizontal scaling** — adding instances only increases throughput; there is no shared mutable state outside the database.
- **GeoIP latency** — the `RestClient` has a 2-second connect and read timeout; a slow or unavailable provider surfaces as a fast 502 rather than a hung thread.

---

## Possible Extensions / Out of Scope

The following features were deliberately excluded (YAGNI) to keep the service focused:

- **Authentication / authorization** — no token validation on create or redeem; a production system would add an API key or OAuth2 layer.
- **Coupon expiry** — no `valid_from` / `valid_until` window; adding this requires a schema column and a domain check.
- **Discount values** — coupons carry no monetary value in this model; extending to percentage or fixed-amount discounts would add a `discount_type` + `discount_value` field.
- **Audit log / event stream** — redemptions are stored but not published to an event bus; integrating Kafka or an outbox pattern is a natural next step for downstream consumers.

---

## Operational Notes

- **Hibernate WARN on expected constraint violations** — when a duplicate redemption or an over-capacity attempt occurs, Hibernate logs a `WARN` from `org.hibernate.engine.jdbc.spi.SqlExceptionHelper` (SQLState 23505 for unique-constraint violation, 23003/23503 for FK). These are caught and translated to the appropriate HTTP responses (`ALREADY_REDEEMED`, `COUPON_EXHAUSTED`). To quiet them in production, raise that logger to `ERROR` in your logging configuration:
  ```yaml
  logging:
    level:
      org.hibernate.engine.jdbc.spi.SqlExceptionHelper: ERROR
  ```
- **Maven wrapper checksum** — `.mvn/wrapper/maven-wrapper.properties` does not include a `distributionSha256Sum` pin. For a supply-chain-hardened build, add the SHA-256 of the Maven distribution zip to prevent tampering.
