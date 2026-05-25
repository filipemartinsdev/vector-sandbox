# AGENTS.md

## Project

Spring Boot 3.5.x / Java 21 — vector search sandbox using Spring AI + OpenAI embeddings + pgvector.

## Setup

- **Build**: `./mvnw clean package -DskipTests`
- **Run**: `docker compose up --build` (requires `OPENAI_API_KEY` env var supplied to the app container)
- **Test**: `./mvnw test` — uses H2 in-memory, Flyway disabled, no pgvector/embedding exercised
- **Lint/format**: none configured

## Architecture

- `com.vector_sandbox` — package name uses **underscore** (`vector_sandbox`), not hyphen
- `application.yaml` — pgvector index: HNSW, cosine distance, 1536 dimensions; OpenAI model: `text-embedding-3-small`
- `application-test.yaml` — H2 + `ddl-auto: create` overrides prod config; only loads with `@ActiveProfiles("test")`
- **Product** entity — `id` (UUID), `name`, `description`. Embedding column lives in the DB only (Dual-write: JPA saves the row, Spring AI `VectorStore` saves the embedding)
- **Flyway** (`V1__init.sql`) — creates `vector` extension, `product` table with `vector(1536)` column, and HNSW index; disabled in tests
- `GET /products?query=...` — similarity search (topK=30); no query returns all products
- `POST /products` — saves product + generates embedding (name + ". " + description)

## Gotchas

- `.env` contains a real `OPENAI_API_KEY` but is **not in `.gitignore`** — do not commit it
- The `Product` Java entity has no `embedding` field — vector storage is managed solely via Spring AI's `VectorStore` abstraction
- `ProductRepository` is a plain `JpaRepository` with no custom queries
- Lombok is enabled via `maven-compiler-plugin` annotation processor config (not just `@Data` usage — `@Getter`/`@Setter`/`@NoArgsConstructor`/`@AllArgsConstructor`)
- Spring AI pgvector starter version `2.0.0-M6` is a milestone release
