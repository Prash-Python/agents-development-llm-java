package com.stockpredict.rag.web;

import com.stockpredict.rag.service.EmbeddingService;
import com.stockpredict.rag.service.RagService;
import com.stockpredict.rag.service.RagService.RagAnswer;
import com.stockpredict.vector.repository.EmbeddingRepository;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/rag")
@RequiredArgsConstructor
public class RagController {

    private final RagService rag;
    private final EmbeddingService embeddings;
    private final EmbeddingRepository repository;

    /**
     * Ingest a new document chunk into the vector store.
     */
    @PostMapping("/documents")
    public Map<String, Object> ingest(@RequestBody IngestRequest req) {
        float[] emb = embeddings.embed(req.content());
        UUID id = repository.save(req.symbol(), req.source(), req.content(),
                req.metadata() == null ? Map.of() : req.metadata(), emb);
        return Map.of("id", id, "dimension", emb.length);
    }

    /**
     * Answer a question using the RAG pipeline.
     */
    @PostMapping("/query")
    public RagAnswer query(@RequestBody QueryRequest req) {
        return rag.answer(req.question(), req.symbol(), req.k() == 0 ? 5 : req.k());
    }

    public record IngestRequest(
            @NotBlank String content,
            String symbol,
            String source,
            Map<String, Object> metadata
    ) {
    }

    public record QueryRequest(
            @NotBlank String question,
            String symbol,
            int k
    ) {
    }
}
