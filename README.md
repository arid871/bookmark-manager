# Bookmark Manager

![CI](https://github.com/arid871/bookmark-manager/actions/workflows/ci.yml/badge.svg)

A Spring Boot REST microservice for managing bookmarks, built with a clean layered architecture (controller → service → repository), backed by PostgreSQL via Spring Data JPA, fully tested, containerized, and continuously integrated via GitHub Actions.

## Tech Stack

- **Java 17** / **Spring Boot 4.0**
- **Spring Data JPA** + **PostgreSQL**
- **JUnit 5** + **Mockito** (15 tests, 86% instruction coverage via JaCoCo)
- **Docker** (multi-stage build)
- **Apache Kafka** + **Zookeeper** (event-driven bookmark-creation notifications, via Docker Compose)
- **GitHub Actions** (CI on every push)
- Built in **IntelliJ IDEA**

## Architecture

```mermaid
flowchart LR
    Client[Client<br/>HTTP/JSON] <--> Controller[Controller<br/>REST API]
    Controller <--> Service[Service<br/>Business Logic]
    Service <--> Repository[Repository<br/>Spring Data JPA]
    Repository <--> DB[(PostgreSQL)]
```

**Design rationale:** The project follows a standard three-layer architecture to separate concerns. The `BookmarkController` handles HTTP request/response mapping and input validation only; it delegates all business logic to `BookmarkService`, which is the single place that would hold rules like duplicate-checking or tag normalization if added later. `BookmarkRepository` extends Spring Data JPA's `JpaRepository`, so standard CRUD and simple queries (like `findByTag`) require no boilerplate. This separation means each layer can be tested in isolation — the service layer is tested with Mockito-mocked repositories, and the controller layer is tested with `@WebMvcTest` and a mocked service — without needing a real database for most tests, keeping the suite fast while still covering the full request path.

## API Endpoints

| Method | Endpoint               | Description                            |
|--------|------------------------|-----------------------------------------|
| GET    | `/api/bookmarks`       | List all bookmarks (optional `?tag=`)   |
| GET    | `/api/bookmarks/{id}`  | Get a single bookmark by ID             |
| POST   | `/api/bookmarks`       | Create a new bookmark                   |
| PUT    | `/api/bookmarks/{id}`  | Update an existing bookmark             |
| DELETE | `/api/bookmarks/{id}`  | Delete a bookmark                       |

## Running Locally

**Prerequisites:** Docker, Java 17

1. Start PostgreSQL:
```bash
   docker run --name bookmark-postgres -e POSTGRES_USER=bookmark -e POSTGRES_PASSWORD=bookmark -e POSTGRES_DB=bookmarkdb -p 5433:5432 -d postgres:16
```

2. Run the app:
```bash
   ./mvnw spring-boot:run
```

3. The API is available at `http://localhost:8080/api/bookmarks`

## Running Tests

```bash
./mvnw test
```

Generates a coverage report at `target/site/jacoco/index.html`.

## Running with Docker

```bash
docker build -t bookmark-manager .
docker run -p 8081:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5433/bookmarkdb \
  -e SPRING_DATASOURCE_USERNAME=bookmark \
  -e SPRING_DATASOURCE_PASSWORD=bookmark \
  bookmark-manager
```

## CI/CD

Every push to `main` triggers a GitHub Actions workflow that spins up a Postgres service container, runs the full test suite against it, and builds the application JAR — see [`.github/workflows/ci.yml`](.github/workflows/ci.yml).

## Event Streaming (Kafka)

As a stretch goal beyond the core spec, the service publishes a Kafka event every time a bookmark is created, demonstrating an event-driven pattern alongside the synchronous REST API.

- **Producer:** `BookmarkEventProducer` publishes a `bookmark-events` message whenever `POST /api/bookmarks` succeeds.
- **Consumer:** `BookmarkEventConsumer` subscribes to `bookmark-events` and logs each message, simulating a downstream service reacting to bookmark creation (e.g. a notification or search-indexing service in a larger system).
- **Infrastructure:** Kafka and Zookeeper run alongside PostgreSQL via Docker Compose, so the whole stack — API, database, and message broker — starts with a single command.

### Running with Kafka

```bash
docker compose up -d
```

This starts PostgreSQL, Zookeeper, and Kafka together. Then run the app as usual (`./mvnw spring-boot:run`). Creating a bookmark via the API will publish an event that the consumer picks up and logs, visible in the application console:

```
Received Kafka event: Bookmark created: <title>
```
