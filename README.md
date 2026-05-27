# Stocks Prediction Platform (Java, multi-module)

A real-time, multi-module Java application that predicts current and
future **stock** prices and **SIP (Systematic Investment Plan)**
performance using:

- **PostgreSQL + pgvector** for relational + vector storage,
- **RAG** (Retrieval-Augmented Generation) for grounded narratives,
- **Transformers** for time-series forecasting,
- **Docker Compose** for one-command local deployment.

> Educational / informational only. **Not investment advice.**

---

## Architecture at a glance

```
client ──▶ api-gateway ──┬──▶ data-ingestion  ──▶ Postgres (history)
                         ├──▶ rag-engine      ──▶ Postgres (pgvector) + Ollama
                         ├──▶ prediction-svc  ──▶ Postgres (history) + transformer
                         └──▶ sip-service     ──▶ prediction-service
```

See [`ARCHITECTURE.md`](ARCHITECTURE.md) for a detailed module diagram
and data-flow walk-through.

## Modules

| Module                                   | Port  | Description |
| ---------------------------------------- | ----- | ----------- |
| [`common`](common/README.md)             |   —   | Shared DTOs, error envelope, vector math. |
| [`vector-store`](vector-store/README.md) |   —   | pgvector schema (Flyway), embedding & history repositories. |
| [`data-ingestion`](data-ingestion/README.md)         | 8081 | Real-time quote polling + SSE fan-out. |
| [`rag-engine`](rag-engine/README.md)     | 8082 | Embedding + retrieval + LLM grounded answers. |
| [`prediction-service`](prediction-service/README.md) | 8083 | Transformer-based price forecasting. |
| [`sip-service`](sip-service/README.md)   | 8084 | SIP projection with pessimistic/optimistic bands. |
| [`api-gateway`](api-gateway/README.md)   | 8080 | Public REST + SSE entry point with Swagger UI. |

## Quick start

```bash
# 1. Configure env (defaults are fine for local).
cp .env.example .env

# 2. Build all modules.
./mvnw -DskipTests package
# or: mvn -DskipTests package

# 3. Bring the stack up.
docker compose up --build
```

Wait until Ollama finishes pulling the chat + embedding models (one-off,
~5 minutes), then:

```bash
# Ingest a few news snippets so RAG has something to retrieve.
curl -X POST http://localhost:8080/api/v1/rag/documents \
  -H 'Content-Type: application/json' \
  -d '{
    "content": "Apple reported record Q3 services revenue and guided Q4 above estimates.",
    "symbol":  "AAPL",
    "source":  "press-release",
    "metadata": {"sentiment":"positive"}
  }'

# Forecast AAPL 14 days out, with a RAG-grounded narrative.
curl -X POST http://localhost:8080/api/v1/predict \
  -H 'Content-Type: application/json' \
  -d '{"symbol":"AAPL","horizonDays":14,"includeRag":true}'

# Project a 5-year SIP @ ₹5,000 / month into RELIANCE.NS.
curl -X POST http://localhost:8080/api/v1/sip/project \
  -H 'Content-Type: application/json' \
  -d '{"fundSymbol":"RELIANCE.NS","monthlyContribution":5000,"durationMonths":60}'

# Stream live ticks for AAPL.
curl -N "http://localhost:8080/api/v1/ticks?symbol=AAPL"
```

## Documentation

| Topic         | File                                       |
| ------------- | ------------------------------------------ |
| Architecture  | [`ARCHITECTURE.md`](ARCHITECTURE.md)       |
| API reference | [`docs/api.md`](docs/api.md)               |
| Deployment    | [`docs/deployment.md`](docs/deployment.md) |
| ML models     | [`docs/ml-models.md`](docs/ml-models.md)   |

Each module also ships its own `README.md`.

## Tech stack

- **Language**: Java 21
- **Framework**: Spring Boot 3.3, Spring AI (Ollama starter)
- **Build**: Maven 3.9 multi-module
- **Database**: PostgreSQL 16 with `pgvector`
- **Migrations**: Flyway
- **LLM/Embeddings**: Ollama (`llama3.1:8b`, `nomic-embed-text`)
- **Forecasting**: Transformer forward pass (Java) — pluggable to ONNX
  via DJL / `onnxruntime-engine`.
- **Streaming**: Reactor `Sinks.Many` + Server-Sent Events
- **Containerization**: Docker Compose

## Repository layout

```
.
├── api-gateway/
├── common/
├── data-ingestion/
├── docker/
│   └── postgres/init.sql
├── docker-compose.yml
├── docs/
│   ├── api.md
│   ├── deployment.md
│   └── ml-models.md
├── prediction-service/
├── rag-engine/
├── sip-service/
├── vector-store/
├── ARCHITECTURE.md
├── pom.xml
└── README.md
```

## Roadmap

- Replace the Java transformer with a trained ONNX model via DJL.
- Swap the polling job for a websocket feed (Finnhub / Alpaca).
- Add a Kafka backbone so multiple ingestion pods can fan out.
- Helm chart + Kubernetes manifests under `deploy/k8s/`.
- A lightweight web UI (Next.js) consuming the `/api/v1/ticks` SSE stream.

## License

MIT — see [LICENSE](LICENSE).
