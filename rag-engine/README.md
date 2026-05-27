# rag-engine

Retrieval-Augmented Generation pipeline.

## Pipeline

```
question ──▶ EmbeddingService ──▶ Retriever ──▶ pgvector top-k
                                       │
                                       ▼
                              prompt builder + ChatClient (Ollama)
                                       │
                                       ▼
                              grounded answer + citations
```

## Endpoints

### Ingest a document

```
POST /api/v1/rag/documents
{
  "content": "Apple Q3 earnings beat estimates ...",
  "symbol":  "AAPL",
  "source":  "press-release",
  "metadata": { "sentiment": "positive" }
}
```

### Ask a grounded question

```
POST /api/v1/rag/query
{
  "question": "What is the recent sentiment around AAPL?",
  "symbol":   "AAPL",
  "k": 5
}
```

Response includes the model answer plus the cited chunks with similarity scores.

## Models

By default the module talks to a local **Ollama** server:

| Purpose    | Default model         | Override env var          |
| ---------- | --------------------- | ------------------------- |
| Embeddings | `nomic-embed-text`    | `OLLAMA_EMBEDDING_MODEL`  |
| Chat       | `llama3.1:8b`         | `OLLAMA_CHAT_MODEL`       |

Both models are pulled automatically by the Ollama container in
`docker-compose.yml`.

> The `nomic-embed-text` model produces 768-dim vectors, which matches
> the `VECTOR(768)` column in `V1__init_pgvector.sql`. If you switch to a
> different embedding model, update the migration accordingly.
