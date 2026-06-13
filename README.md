# Courier Tracking

A RESTful web application that ingests **streaming courier geolocations**
`(time, courier, lat, lng)` and:

1. **Logs store entrances** — records when a courier enters a **100 m** radius of
   any Migros store. Re-entries to the **same** store within **1 minute** are not
   counted as a new entrance (handles GPS jitter / lingering at the boundary).
2. **Answers total-distance queries** — exposes
   `Double getTotalTravelDistance(courierId)` and a matching REST endpoint.

Built with **Java 21 + Spring Boot 3**, designed for **high-throughput,
concurrent** ingestion. Store locations are loaded from
[`src/main/resources/stores.json`](src/main/resources/stores.json).

---

## Quick start

### Option A — Docker (no local Java/Maven needed)

```bash
docker compose up --build
# or: ./run.sh docker
```

### Option B — Local (Maven + JDK 21)

```bash
./run.sh            # mvn spring-boot:run
# or: mvn spring-boot:run
```

The app starts on **http://localhost:8080**.
Interactive API docs (Swagger UI): **http://localhost:8080/swagger-ui.html**

### Run the tests

```bash
./run.sh test       # or: mvn test
```

### End-to-end smoke test (against a running instance)

```bash
./test-requests.sh                       # uses http://localhost:8080
```

This sends pings into the Ataşehir store radius and prints the resulting
entrances (expect **2**) and total travel distance.

---

## API

| Method | Path | Description |
|--------|------|-------------|
| `POST` | `/api/v1/locations` | Ingest a single location ping |
| `POST` | `/api/v1/locations/batch` | Ingest many pings in one request |
| `GET`  | `/api/v1/couriers/{courierId}/total-distance` | Total distance travelled (meters) |
| `GET`  | `/api/v1/couriers/{courierId}/entrances` | Logged store entrances |
| `GET`  | `/api/v1/stores` | Loaded store catalog |
| `GET`  | `/swagger-ui.html` | Interactive API documentation |

### Examples

```bash
# Single ping
curl -X POST http://localhost:8080/api/v1/locations \
  -H 'Content-Type: application/json' \
  -d '{"courierId":"c1","time":"2024-01-01T10:00:00Z","lat":40.9923807,"lng":29.1244229}'

# Batch
curl -X POST http://localhost:8080/api/v1/locations/batch \
  -H 'Content-Type: application/json' \
  -d '{"locations":[
        {"courierId":"c1","time":"2024-01-01T10:00:00Z","lat":40.99,"lng":29.12},
        {"courierId":"c1","time":"2024-01-01T10:01:00Z","lat":41.00,"lng":29.10}
      ]}'

# Total distance
curl http://localhost:8080/api/v1/couriers/c1/total-distance
# {"courierId":"c1","totalDistanceMeters":1234.56}

# Entrances
curl http://localhost:8080/api/v1/couriers/c1/entrances
```

Ingestion returns **202 Accepted**; invalid payloads return **400** with an
RFC-7807 problem body.

---

## Architecture

Event-driven, layered design. Ingestion accepts a ping and publishes an event;
independent observers handle entrance detection and distance accumulation, so
the two concerns stay decoupled and new processors can be added without touching
the ingestion path.

```
POST /locations ─► LocationIngestionService ─► publish(LocationReceivedEvent)
                                                    │
                       ┌────────────────────────────┴────────────────────────────┐
                       ▼                                                           ▼
            StoreEntranceListener                                       TravelDistanceListener
   (100 m check + 1-min suppression → entrance log)        (Haversine of consecutive points → running total)
```

### Design patterns

| Pattern | Where | Why |
|---------|-------|-----|
| **Strategy** | [`DistanceCalculator`](src/main/java/com/migros/couriertracking/geo/DistanceCalculator.java) + [`HaversineDistanceCalculator`](src/main/java/com/migros/couriertracking/geo/HaversineDistanceCalculator.java) | The distance algorithm is pluggable (Haversine today, Vincenty/equirectangular later) without changing callers. |
| **Observer** | [`LocationReceivedEvent`](src/main/java/com/migros/couriertracking/event/LocationReceivedEvent.java) + the two `@EventListener`s | Decouples ingestion from processing; adding a consumer needs no change to existing code. |
| **Repository** *(bonus)* | [`*Repository`](src/main/java/com/migros/couriertracking/repository) interfaces + in-memory impls | Storage is hidden behind interfaces; swapping to Postgres/Redis touches one package. |

(Spring beans are also **Singletons** by default.)

### Concurrency & high traffic

- **Per-courier state** lives in a `ConcurrentHashMap`; updates go through
  `compute(...)`, which locks only the affected bin (**lock striping**). Pings
  for different couriers never contend; pings for the same courier are
  serialized, keeping the running distance consistent **without a global lock**.
- **Entrance de-duplication** is performed atomically inside the same per-pair
  `compute`, so the 1-minute rule holds even under concurrent pings.
- **Batch endpoint** lets clients push many pings per request for throughput.
- Event listeners run synchronously on the request thread by default; the app is
  `@EnableAsync`-ready if you later want to offload processing to a thread pool.

---

## Business-rule assumptions

- **Entrance radius**: `distance(courier, store) ≤ 100 m` (configurable via
  `geofence.radius-meters`).
- **Re-entry suppression**: a courier seen inside a store's radius is logged
  again only if **more than 60 s** passed since the last in-radius sighting of
  that courier at that store (configurable via `geofence.reentry-window-seconds`).
  The presence timestamp is refreshed on every in-radius ping, so continuously
  lingering inside — or jittering across the boundary — is logged once, while a
  genuine return after being away is logged again.
- **Distance**: sum of Haversine distances between **consecutive** pings of a
  courier. Streaming data is assumed roughly time-ordered; out-of-order arrivals
  are tolerated (the entrance presence timestamp never moves backwards).
- **Time** is an ISO-8601 instant (e.g. `2024-01-01T10:00:00Z`).

---

## Configuration

`src/main/resources/application.yml`:

```yaml
geofence:
  radius-meters: 100
  reentry-window-seconds: 60
  stores-resource: classpath:stores.json
```

Override at runtime, e.g.:

```bash
java -jar target/courier-tracking-1.0.0.jar --geofence.radius-meters=150
```

---

## Tests

| Test | Covers |
|------|--------|
| `HaversineDistanceCalculatorTest` | Distance accuracy & symmetry |
| `StoreEntranceDetectionTest` | 100 m boundary + 1-minute re-entry rule |
| `TravelDistanceServiceTest` | Consecutive-segment accumulation |
| `LocationControllerTest` | REST contract + validation (MockMvc) |
| `ConcurrencyIntegrationTest` | Per-courier distance stays correct under parallel ingestion |

---

## Project layout

```
src/main/java/com/migros/couriertracking/
├── config/      # properties, store loader, OpenAPI
├── controller/  # REST endpoints + error handling
├── dto/         # request/response models + validation
├── domain/      # GeoPoint, Store, CourierLocation, StoreEntrance, CourierState
├── event/       # LocationReceivedEvent + observers
├── geo/         # DistanceCalculator strategy
├── repository/  # interfaces + in-memory implementations
└── service/     # ingestion + query services
```
