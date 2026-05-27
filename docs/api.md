# API Reference

All endpoints are exposed through the **api-gateway** on port `8080`.

Interactive Swagger UI: `http://localhost:8080/docs`

---

## 1. Live ticks (Server-Sent Events)

```
GET /api/v1/ticks?symbol=AAPL
Accept: text/event-stream
```

Each event is a `StockTick`:

```json
{
  "symbol": "AAPL",
  "price": 234.12,
  "volume": 1500,
  "bid": 234.10,
  "ask": 234.14,
  "timestamp": "2026-05-27T12:34:56Z",
  "source": "yahoo"
}
```

Curl:

```bash
curl -N "http://localhost:8080/api/v1/ticks?symbol=AAPL"
```

---

## 2. Predict a stock

```
POST /api/v1/predict
Content-Type: application/json

{
  "symbol": "AAPL",
  "horizonDays": 14,
  "includeRag": true
}
```

Response:

```json
{
  "symbol": "AAPL",
  "currentPrice": 230.45,
  "forecast": [
    {
      "date": "2026-05-28T12:34:56Z",
      "predictedPrice": 231.10,
      "lowerBound": 226.45,
      "upperBound": 235.75
    }
  ],
  "confidence": 0.78,
  "modelName": "transformer-forecaster-v1",
  "narrative": "AAPL shows positive earnings momentum...",
  "generatedAt": "2026-05-27T12:34:56Z"
}
```

---

## 3. Project a SIP

```
POST /api/v1/sip/project
Content-Type: application/json

{
  "fundSymbol": "RELIANCE.NS",
  "monthlyContribution": 5000,
  "durationMonths": 60,
  "expectedAnnualReturn": null
}
```

If `expectedAnnualReturn` is null, the service calls the
prediction-service for a 252-day forecast and uses the implied CAGR.

---

## 4. RAG: ingest a document

```
POST /api/v1/rag/documents
Content-Type: application/json

{
  "content": "Apple beat Q3 earnings expectations...",
  "symbol": "AAPL",
  "source": "press-release",
  "metadata": { "sentiment": "positive" }
}
```

---

## 5. RAG: query

```
POST /api/v1/rag/query
Content-Type: application/json

{
  "question": "What is the recent sentiment around AAPL?",
  "symbol": "AAPL",
  "k": 5
}
```

Response includes `answer` plus the cited chunks with similarity scores.
