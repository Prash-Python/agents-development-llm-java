package com.stockpredict.vector.repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.pgvector.PGvector;
import com.stockpredict.common.error.ServiceException;
import com.stockpredict.common.model.RagDocument;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Repository for storing and querying embeddings in pgvector.
 *
 * <p>Similarity search uses the cosine distance operator {@code <=>}. Lower
 * distance means more similar; we expose it back as {@code 1 - distance} so
 * callers see a familiar similarity score.
 */
@Repository
public class EmbeddingRepository {

    private final JdbcTemplate jdbc;
    private final ObjectMapper mapper;

    public EmbeddingRepository(JdbcTemplate jdbc, ObjectMapper mapper) {
        this.jdbc = jdbc;
        this.mapper = mapper;
    }

    /**
     * Persist a new RAG document with its embedding.
     */
    public UUID save(String symbol, String source, String content,
                     Map<String, Object> metadata, float[] embedding) {
        UUID id = UUID.randomUUID();
        try {
            jdbc.update("""
                            INSERT INTO rag_documents (id, symbol, source, content, metadata, embedding)
                            VALUES (?, ?, ?, ?, ?::jsonb, ?)
                            """,
                    id, symbol, source, content,
                    mapper.writeValueAsString(metadata == null ? Map.of() : metadata),
                    new PGvector(embedding));
            return id;
        } catch (JsonProcessingException e) {
            throw new ServiceException("VECTOR_STORE_SAVE_FAIL", "Failed to serialize metadata", e);
        }
    }

    /**
     * k-NN cosine search restricted to an optional symbol.
     *
     * @param queryEmbedding query vector
     * @param k              number of neighbours
     * @param symbolFilter   optional ticker filter; pass {@code null} to search all
     */
    public List<ScoredDocument> similaritySearch(float[] queryEmbedding, int k, String symbolFilter) {
        PGvector q = new PGvector(queryEmbedding);
        String sql = """
                SELECT id, symbol, source, content, metadata, embedding, created_at,
                       1 - (embedding <=> ?) AS similarity
                FROM rag_documents
                WHERE (? IS NULL OR symbol = ?)
                ORDER BY embedding <=> ?
                LIMIT ?
                """;
        return jdbc.query(sql, scoredDocumentMapper(), q, symbolFilter, symbolFilter, q, k);
    }

    private RowMapper<ScoredDocument> scoredDocumentMapper() {
        return (rs, rowNum) -> {
            try {
                String metaJson = rs.getString("metadata");
                Map<String, Object> meta = metaJson == null
                        ? Map.of()
                        : mapper.readValue(metaJson, Map.class);
                PGvector emb = (PGvector) rs.getObject("embedding");
                Timestamp ts = rs.getTimestamp("created_at");
                RagDocument doc = new RagDocument(
                        rs.getString("id"),
                        rs.getString("content"),
                        emb == null ? new float[0] : emb.toArray(),
                        meta,
                        ts == null ? Instant.now() : ts.toInstant()
                );
                return new ScoredDocument(doc, rs.getDouble("similarity"));
            } catch (Exception e) {
                throw new ServiceException("VECTOR_STORE_READ_FAIL", "Failed to map row", e);
            }
        };
    }

    public record ScoredDocument(RagDocument document, double similarity) {
    }
}
