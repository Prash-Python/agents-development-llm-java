# vector-store

PostgreSQL-backed embedding and time-series repository.

## Schema

| Table              | Purpose                                                              |
| ------------------ | -------------------------------------------------------------------- |
| `rag_documents`    | RAG document chunks + 768-dim cosine-indexed `vector` embedding.     |
| `stock_history`    | OHLCV time-series, primary key `(symbol, ts)`.                       |
| `prediction_cache` | Cached transformer outputs keyed by `(symbol, horizon_days)`.        |

Migrations live in `src/main/resources/db/migration/` and are run by Flyway
on application startup.

## Usage

Add the dependency to a Spring Boot module:

```xml
<dependency>
    <groupId>com.stockpredict</groupId>
    <artifactId>vector-store</artifactId>
</dependency>
```

The `VectorStoreAutoConfiguration` is registered via Spring Boot's
`AutoConfiguration.imports`, so the `EmbeddingRepository` and
`StockHistoryRepository` beans are available automatically.

### Similarity search

```java
List<ScoredDocument> hits = embeddingRepository.similaritySearch(queryVec, 5, "AAPL");
```

Results are ordered by cosine distance ascending and returned with a
`similarity = 1 - distance` score.
