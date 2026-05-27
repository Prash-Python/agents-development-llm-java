# Architecture

## High-level

```
                    ┌──────────────────────────────┐
                    │        api-gateway           │
                    │  (REST + SSE + Swagger UI)   │
                    └──────────────┬───────────────┘
                                   │
        ┌──────────────────┬───────┴───────┬──────────────────┐
        │                  │               │                  │
        ▼                  ▼               ▼                  ▼
 ┌─────────────┐    ┌────────────┐  ┌────────────┐    ┌──────────────┐
 │ data-       │    │ rag-engine │  │ prediction │    │ sip-service  │
 │ ingestion   │    │ (Spring AI)│  │ -service   │    │              │
 └──────┬──────┘    └─────┬──────┘  └─────┬──────┘    └──────┬───────┘
        │                 │                │                  │
        │      ┌──────────┴────────────────┴──────────────────┤
        │      │                                              │
        ▼      ▼                                              ▼
 ┌───────────────────┐                           ┌────────────────────┐
 │    postgres +     │                           │  ollama (LLM +     │
 │   pgvector        │                           │  embedding model)  │
 └───────────────────┘                           └────────────────────┘
```

## Modules

| Module               | Responsibility                                                         |
| -------------------- | ---------------------------------------------------------------------- |
| `common`             | Shared DTOs (`StockTick`, `PredictionRequest/Response`, `SipRequest/Response`, `RagDocument`), error envelope, vector math. |
| `vector-store`       | pgvector schema (Flyway), `EmbeddingRepository`, `StockHistoryRepository`. Auto-configured Spring Boot library. |
| `data-ingestion`     | Polls quote providers (default Yahoo), persists OHLCV to Postgres, fans live ticks out as SSE via a Reactor sink. |
| `rag-engine`         | Embedding + retrieval + LLM call. Uses Spring AI's Ollama starter for both embeddings and chat. |
| `prediction-service` | Transformer forward pass over recent closes, optional RAG-grounded narrative. |
| `sip-service`        | Month-by-month SIP projection; pulls implied CAGR from prediction-service if not given. |
| `api-gateway`        | Single REST + SSE entry point; OpenAPI / Swagger UI at `/docs`.        |

## Data flow

### Real-time ticks
1. `QuotePollingJob` ticks every `stocks.poll.delay-ms` (default 15 s).
2. `YahooQuoteProvider` returns a `StockTick`.
3. The tick is published on the in-process `TickStream` and persisted via
   `StockHistoryRepository`.
4. `IngestController` exposes the same flux as Server-Sent Events.
5. `api-gateway` proxies the SSE stream to clients.

### Prediction
1. Client `POST /api/v1/predict` to the gateway.
2. Gateway forwards to `prediction-service`.
3. `PredictionService` reads the last `HISTORY_WINDOW=90` closes.
4. `TransformerForecaster` produces a horizon trajectory with bands.
5. If `includeRag=true`, `prediction-service` calls `rag-engine` for a
   grounded narrative.

### SIP projection
1. Client `POST /api/v1/sip/project` to the gateway.
2. `SipCalculator` either uses the supplied `expectedAnnualReturn` or
   calls `prediction-service` for an implied 1-year CAGR.
3. Computes the month-by-month schedule and bands.

### RAG
1. Document ingestion: text → embedding (Ollama `nomic-embed-text`) →
   `rag_documents` row in pgvector.
2. Query: question → embedding → `embedding <=> ?` cosine search →
   top-k chunks → stuffed prompt → chat model → grounded answer.

## Why these choices

- **PostgreSQL + pgvector**: a single dependency for relational data
  (`stock_history`, `prediction_cache`) AND vector search.
- **Spring AI**: vendor-neutral abstractions over Ollama / OpenAI /
  Bedrock; one annotation away from swapping providers.
- **Multi-module Maven**: every service is independently deployable but
  reuses the typed `common` and `vector-store` libraries.
- **Reactor `Sinks.Many`**: lets ingestion fan-out to many SSE consumers
  with backpressure handling, no Kafka needed for the dev loop.
- **Ollama**: keeps the entire stack runnable on a laptop with no
  external API keys; Spring AI's starter swaps it for OpenAI in one POM
  edit.
