# api-gateway

Public REST entry point that fronts every internal service.

## Routes

| Method | Path                    | Backend             |
| ------ | ----------------------- | ------------------- |
| GET    | `/api/v1/ticks`         | data-ingestion      |
| POST   | `/api/v1/predict`       | prediction-service  |
| POST   | `/api/v1/sip/project`   | sip-service         |
| POST   | `/api/v1/rag/query`     | rag-engine          |
| POST   | `/api/v1/rag/documents` | rag-engine          |
| GET    | `/docs`                 | Swagger UI          |
| GET    | `/actuator/health`      | service health      |

## Why a gateway?

- Single ingress: TLS termination, auth, rate-limiting, CORS — all in one
  place.
- Protocol bridging: the gateway exposes SSE for `/ticks` even though the
  client never has to know which container actually produces them.
- Versioning: gives us a stable `/api/v1/...` surface even if internal
  services churn.
