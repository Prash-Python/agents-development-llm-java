package com.stockpredict.rag.service;

import com.stockpredict.vector.repository.EmbeddingRepository;
import com.stockpredict.vector.repository.EmbeddingRepository.ScoredDocument;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Embeds the user query and runs a top-k similarity search over the vector
 * store, optionally filtered by symbol.
 */
@Service
@RequiredArgsConstructor
public class Retriever {

    private final EmbeddingService embeddings;
    private final EmbeddingRepository repository;

    public List<ScoredDocument> retrieve(String query, String symbol, int k) {
        float[] qvec = embeddings.embed(query);
        return repository.similaritySearch(qvec, k, symbol);
    }
}
