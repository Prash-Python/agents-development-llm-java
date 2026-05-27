-- Enable the pgvector extension. Idempotent.
CREATE EXTENSION IF NOT EXISTS vector;

-- Embedding store for RAG documents (news, filings, analyst notes...).
CREATE TABLE IF NOT EXISTS rag_documents (
    id          UUID PRIMARY KEY,
    symbol      VARCHAR(32),
    source      VARCHAR(64),
    content     TEXT NOT NULL,
    metadata    JSONB NOT NULL DEFAULT '{}'::jsonb,
    embedding   VECTOR(768) NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- IVFFlat index for ANN search over cosine distance. Tune `lists` per dataset size.
CREATE INDEX IF NOT EXISTS idx_rag_documents_embedding
    ON rag_documents
    USING ivfflat (embedding vector_cosine_ops)
    WITH (lists = 100);

CREATE INDEX IF NOT EXISTS idx_rag_documents_symbol ON rag_documents (symbol);
CREATE INDEX IF NOT EXISTS idx_rag_documents_metadata ON rag_documents USING gin (metadata);

-- OHLCV history powering the prediction models.
CREATE TABLE IF NOT EXISTS stock_history (
    symbol      VARCHAR(32) NOT NULL,
    ts          TIMESTAMPTZ NOT NULL,
    open        NUMERIC(18,6),
    high        NUMERIC(18,6),
    low         NUMERIC(18,6),
    close       NUMERIC(18,6) NOT NULL,
    volume      BIGINT,
    PRIMARY KEY (symbol, ts)
);

CREATE INDEX IF NOT EXISTS idx_stock_history_symbol_ts ON stock_history (symbol, ts DESC);

-- Cached predictions (used to throttle expensive transformer calls).
CREATE TABLE IF NOT EXISTS prediction_cache (
    id            UUID PRIMARY KEY,
    symbol        VARCHAR(32) NOT NULL,
    horizon_days  INT NOT NULL,
    payload       JSONB NOT NULL,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    expires_at    TIMESTAMPTZ NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_prediction_cache_lookup
    ON prediction_cache (symbol, horizon_days, expires_at DESC);
