# spring-shop

The articles service of ACME Shop. Authors create articles, publish them, and every publication is announced on the `article-events` Kafka topic. Readers list published articles and find them through the sitemap.

## Stack

Java 21 · Spring Boot 3.3 · PostgreSQL 16 · Flyway · Kafka · Maven · JUnit 5 · Testcontainers · JaCoCo

## API

| Method | Path | Description |
| --- | --- | --- |
| `GET` | `/api/articles` | Published articles, newest first |
| `GET` | `/api/articles/{id}` | One article |
| `POST` | `/api/articles` | Create a draft: `{"title": "...", "body": "..."}` |
| `POST` | `/api/articles/{id}/publish` | Publish a draft and announce it on Kafka |
| `GET` | `/sitemap.xml` | Sitemap of articles |

## Build and test

Tests need **Docker**: the integration tests start PostgreSQL and Kafka with Testcontainers.

```sh
./mvnw verify          # unit tests, integration tests and the coverage check
./mvnw test            # unit tests only, no Docker needed
```

`verify` fails if line coverage drops below **75%** (JaCoCo). Reports are written to `target/site/jacoco/`.

## Run locally

```sh
docker run -d --name shop-db -e POSTGRES_DB=shop -e POSTGRES_USER=shop -e POSTGRES_PASSWORD=shop -p 5432:5432 postgres:16-alpine
docker run -d --name shop-kafka -p 9092:9092 apache/kafka:3.8.1
SHOP_DB_PASSWORD=shop ./mvnw spring-boot:run
```

| Variable | Default |
| --- | --- |
| `SHOP_DB_URL` | `jdbc:postgresql://localhost:5432/shop` |
| `SHOP_DB_USER` | `shop` |
| `SHOP_DB_PASSWORD` | empty |
| `SHOP_KAFKA_SERVERS` | `localhost:9092` |
| `SHOP_BASE_URL` | `http://localhost:8080` |

## Contributing

- Branch from `main` as `feature/<ticket>-<slug>` or `fix/<ticket>-<slug>`, and open a pull request against `main`.
- Commit messages follow Conventional Commits, for example `feat(articles): add slugs`.
- Every change comes with tests. CI runs `build`, `test` (with `jacoco-check`) and `dependency-review`.
