package com.stockpredict.common.model;

import java.time.Instant;
import java.util.Map;

/**
 * A document chunk persisted in the vector store.
 *
 * @param id         Stable identifier.
 * @param content    Raw text chunk.
 * @param embedding  Embedding vector (typically 768 or 1536 dimensions).
 * @param metadata   Free-form metadata (symbol, source, sentiment...).
 * @param createdAt  Ingestion timestamp.
 */
public record RagDocument(
        String id,
        String content,
        float[] embedding,
        Map<String, Object> metadata,
        Instant createdAt
) {
}
