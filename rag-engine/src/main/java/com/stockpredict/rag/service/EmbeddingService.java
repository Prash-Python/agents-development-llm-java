package com.stockpredict.rag.service;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Wraps the configured Spring AI {@link EmbeddingModel} and converts its
 * {@code float[]}/{@code double[]} outputs into the {@code float[]} that
 * pgvector expects.
 */
@Service
public class EmbeddingService {

    private final EmbeddingModel embeddingModel;

    public EmbeddingService(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    public float[] embed(String text) {
        float[] vec = embeddingModel.embed(text);
        return vec;
    }

    public List<float[]> embedBatch(List<String> texts) {
        return texts.stream().map(this::embed).toList();
    }
}
