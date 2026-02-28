# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Run Commands

### Backend (Micronaut / Gradle)
```bash
# Build
./gradlew build

# Run tests (all)
./gradlew test

# Run a single test class
./gradlew test --tests "net.priceradar.ApplicationIntegrationTest"

# Run a single test method
./gradlew test --tests "net.priceradar.ApplicationIntegrationTest.should_startApplication"

# Run the app locally (requires Postgres on localhost:5432)
./gradlew run

# Build shadow JAR for Docker
./gradlew shadowJar
```

### Frontend (React)
```bash
cd frontend/react-app
npm start    # dev server
npm test     # tests
npm run build
```

### Docker Compose
```bash
# Start infrastructure (postgres, kafka, etc.)
docker compose up dependencies

# Start full stack (requires .env with APP_PREFIX, APP_VERSION, APP_SUFFIX, ports, etc.)
docker compose up
```

## Architecture

The backend is a **Micronaut 4** application following **hexagonal architecture** (ports and adapters). Java 21 with virtual threads.

### Package layout (under `net.priceradar`)
Each domain module has the same internal structure:
```
<domain>/
  adapters/       # inbound (controllers, kafka consumers, schedulers) and outbound (Jsoup parser, etc.)
  core/
    domain/       # @MappedEntity POJOs (the domain model)
    *ServiceImpl  # business logic, implements the inbound port
  ports/
    inbound/      # service interfaces (called by adapters)
    outbound/     # repository/producer interfaces (implemented by adapters or data layer)
```

Domain modules: `categories`, `domains`, `items`, `itemdomains`, `itemimages`, `itemprices`, `admin`.

### Key design decisions
- **Feature flags**: nearly every REST operation is gated by an env var flag (e.g., `ITEMS_REST_WRITE_ENABLED`). The `backend-admin` compose service enables write/delete flags; `backend-agent` enables the price-update scheduler; the plain `backend` service is read-only by default.
- **BaseV1Controller**: all REST controllers extend this abstract class, which provides `processReadResultList`, `processWriteSingleResult`, `processDeleteSingleResult`, etc. Each controller must implement `isWriteEnabled()` and `isDeleteEnabled()`.
- **Kafka**: Kafka integration is partially commented out (TODO markers throughout). Producers/consumers exist but are not wired. Only Postgres is a hard runtime dependency for the standard backend.
- **Price scraping**: `JsoupDomainParser` implements `WebParser` (outbound port). It uses Jsoup with a browser-like user-agent to parse XPath selectors stored per-domain in the `domains` table. Results are cached via Micronaut's Caffeine cache (`local`, 10-minute TTL).
- **Schema generation**: Avro/JSON schemas in `src/main/resources/schemas/` are compiled to POJOs by `jsonschema2pojo` at build time into `build/generated/sources/`.
- **Flyway**: database migrations live in `src/main/resources/db/migration/`. Schema is `price_radar`.
- **Schedulers**: `ItemPriceUpdateBaseScheduler` has concrete subclasses for each frequency (every-half-hour, every-hour, every-half-day, every-day, every-other-day, every-week). Categories assigned to each frequency are configured in `application.yml` under `features.item-prices.categories-update-scheduler`.

### Data model (simplified)
```
Category (group::subgroup)
  └─ Item (UUID, name, metadata)
       ├─ ItemPrice (item_id + timestamp → price_in_eur)
       ├─ ItemDomain (item_id + domain_id → url, thumbnail_url)
       └─ ItemImage (item_id + image_url)
Domain (id=hostname, priceXpath, nameXpath, thumbnailXpath, additionalXpaths, price format symbols)
```

### Testing
Integration tests extend `AllTestContainers`, which spins up Postgres, Kafka, Schema Registry, and Redis via Testcontainers. The test application config is in `src/test/resources/application-test.yml` (port 8484).

### Swagger / OpenAPI
Available at `/swagger-ui/**` when the app is running.
