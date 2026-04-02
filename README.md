# Product Information Aggregator

A backend service that aggregates product information from multiple upstream services into a single, market-aware response. Built as a Kramp Backend Engineering Assignment.

## Architecture

The project is organized as a **Maven multi-module** with two separate Spring Boot applications:

```
product_info_aggregator/
├── aggregator/          → Main aggregator service (port 8080)
├── mock-upstreams/      → Simulated upstream services (port 8081)
└── pom.xml              → Parent POM
```

### Aggregator (port 8080)

Exposes a single REST endpoint that orchestrates parallel calls to 4 upstream services and merges the results with graceful degradation.

### Mock Upstreams (port 8081)

Simulates 4 upstream services with realistic latency and configurable failure rates:

| Service      | Endpoint                              | Latency | Reliability |
|-------------|---------------------------------------|---------|-------------|
| Catalog     | `GET /api/catalog/{productId}`        | ~50ms   | 99.9%       |
| Pricing     | `GET /api/pricing/{productId}`        | ~80ms   | 99.5%       |
| Availability| `GET /api/availability/{productId}`   | ~100ms  | 98.0%       |
| Customer    | `GET /api/customer/{customerId}`      | ~60ms   | 99.0%       |

## How to Run

### Prerequisites

- Java 21+
- Maven 3.9+ (or use the included `mvnw` wrapper)

### Start both applications

**Terminal 1 — Mock Upstreams:**

```bash
./mvnw spring-boot:run -pl mock-upstreams
```

**Terminal 2 — Aggregator:**

```bash
./mvnw spring-boot:run -pl aggregator
```

### Example Requests

**Basic request (no customer context):**

```bash
curl "http://localhost:8080/api/v1/products/PART-001?market=nl-NL"
```

**With customer personalization:**

```bash
curl "http://localhost:8080/api/v1/products/PART-001?market=de-DE&customerId=CUST-001"
```

### Example Response (happy path)

```json
{
  "productId": "PART-001",
  "market": "nl-NL",
  "catalog": {
    "name": "Hydraulische Cilinder Afdichtingsset",
    "description": "Hoogwaardige afdichtingsset voor hydraulische cilinders...",
    "category": "Hydraulics",
    "specs": { "material": "NBR/Steel", "diameter": "50mm", "pressure_rating": "250 bar" },
    "imageUrls": ["https://example.com/images/part-001-1.jpg"]
  },
  "pricing": {
    "status": "AVAILABLE",
    "basePrice": 149.99,
    "currency": "EUR",
    "customerDiscount": 0,
    "finalPrice": 149.99
  },
  "availability": {
    "status": "AVAILABLE",
    "stockLevel": 42,
    "warehouseLocation": "Amsterdam",
    "expectedDelivery": "2026-04-03"
  },
  "customer": {
    "applied": false
  }
}
```

### Example Response (degraded — pricing service down)

```json
{
  "productId": "PART-001",
  "market": "nl-NL",
  "catalog": { "..." : "..." },
  "pricing": {
    "status": "UNAVAILABLE"
  },
  "availability": {
    "status": "AVAILABLE",
    "stockLevel": 42,
    "warehouseLocation": "Amsterdam",
    "expectedDelivery": "2026-04-03"
  },
  "customer": {
    "applied": false
  }
}
```

### Available Test Data

| Products  | Markets          | Customers                |
|-----------|-----------------|--------------------------|
| PART-001  | nl-NL (EUR)     | CUST-001 (PREMIUM, 15%)  |
| PART-002  | de-DE (EUR)     | CUST-002 (STANDARD, 5%)  |
| PART-003  | pl-PL (PLN)     |                          |

### Running Tests

```bash
./mvnw test
```
```bash
./mvnw test -pl aggregator -Dtest="ProductControllerIT"
```

### Health & Metrics

```bash
curl http://localhost:8080/actuator/health
```
```bash
curl http://localhost:8080/actuator/metrics
```

## Key Design Decisions and Trade-offs

### Two separate applications

Rather than in-process mocks, the upstream services run as a standalone Spring Boot app with real HTTP boundaries. This makes the simulation realistic (network latency, connection timeouts, HTTP error codes) while keeping the setup simple (one extra JVM instead of four).

### Parallel orchestration with CompletableFuture + virtual threads

All upstream calls run in parallel using `CompletableFuture.supplyAsync()` on a virtual-thread executor (Java 21). Timeouts are applied at the future level via `orTimeout()`, with defense-in-depth via `SimpleClientHttpRequestFactory` read/connect timeouts on the RestClient. This means the aggregator's total latency is roughly `max(upstream latencies)` rather than their sum.

### Required vs. optional data sources

The Catalog service is treated as **required** — if it fails, the aggregator returns 502 (Bad Gateway) because there's no meaningful product page without basic product info. All other services are **optional** — failures result in degraded sections (`pricing.status = "UNAVAILABLE"`, `availability.status = "UNKNOWN"`, `customer.applied = false`) rather than request failure.

### RestClient over WebClient

The project uses Spring Boot 4.x's `RestClient` (synchronous, fluent API) rather than WebClient (reactive). Since the aggregator uses a traditional servlet stack and the parallelism is handled by `CompletableFuture` + virtual threads, RestClient is the simpler, more appropriate choice.

### Lombok for boilerplate reduction

All DTOs use Lombok (`@Data`, `@NoArgsConstructor`, `@AllArgsConstructor`), keeping them as conventional JavaBean classes with generated getters, setters, `equals`, `hashCode`, and `toString`. Spring beans use `@Slf4j` for logging and `@RequiredArgsConstructor` for constructor injection, eliminating manual boilerplate across both modules.

### Configurable timeouts and reliability

Both applications are fully configurable via `application.yml`. The mock-upstreams' latency and failure rates can be tuned without code changes. The aggregator's per-upstream timeout values are independently configurable.

## What I Would Do Differently With More Time

- **Response caching** — catalog data changes infrequently; a short TTL cache would reduce upstream load
- **Docker Compose** — one-command startup for both services
- **Load testing** — scenarios to validate behavior under concurrent load

## Design Question: Option A — Related Products Service

> "The Assortment team wants to add a 'Related Products' service (200ms latency, 90% reliability). How would your design accommodate this? Should it be required or optional?"

**It should be optional.** The Related Products service has lower reliability (90% vs 98-99.9%) and higher latency (200ms) than the other upstream services. Making it required would degrade the aggregator's overall availability to ~90% — unacceptable for a product detail page.

**How the current design accommodates it:**

1. Create a new `RelatedProductsClient` following the same pattern as the existing clients (RestClient + configured timeout).
2. Add a `relatedProducts` section to `AggregatedProductResponse` with a status indicator.
3. In `ProductAggregationService`, add it as another parallel call via the existing `fetchOptional()` method — identical to how Pricing/Availability are handled.
4. Configure a generous timeout (e.g., 400ms) to account for its higher latency, but cap it to prevent it from dominating the aggregator's total response time.

No architectural changes are needed — the pattern of "launch in parallel, catch failures, merge results" extends naturally to any number of optional data sources.
