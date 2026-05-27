# Deployment Guide

## Local (Docker Compose)

```bash
cp .env.example .env
mvn -DskipTests package
docker compose up --build
```

The first `docker compose up` will pull two Ollama models
(`llama3.1:8b` and `nomic-embed-text`). Allow ~5–10 minutes on a slow
connection. Subsequent starts reuse the cached volume.

### Ports

| Service             | Host port |
| ------------------- | --------- |
| api-gateway         | 8080      |
| data-ingestion      | 8081      |
| rag-engine          | 8082      |
| prediction-service  | 8083      |
| sip-service         | 8084      |
| postgres            | 5432      |
| ollama              | 11434     |

### Health checks

```bash
curl http://localhost:8080/actuator/health
curl http://localhost:8081/actuator/health
curl http://localhost:8082/actuator/health
curl http://localhost:8083/actuator/health
curl http://localhost:8084/actuator/health
```

## Kubernetes (sketch)

The Compose file maps 1:1 to a `Deployment + Service` per module. For
production:

- Replace the in-process `TickStream` with Kafka (one topic per symbol,
  partitioned by symbol hash).
- Move the Ollama chat model behind a dedicated GPU node pool.
- Run Postgres as a managed service (RDS / Cloud SQL / Aurora) with the
  pgvector extension enabled.
- Front the gateway with an Ingress + WAF + rate limiter.

## Configuration

Every module reads from environment variables defined in `.env.example`.
Override per environment via `-e` flags or a Kubernetes ConfigMap.

## Logs

Spring Boot writes JSON logs to stdout. With Compose:

```bash
docker compose logs -f --tail=200 api-gateway
```
