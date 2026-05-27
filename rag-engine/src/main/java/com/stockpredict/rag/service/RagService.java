package com.stockpredict.rag.service;

import com.stockpredict.vector.repository.EmbeddingRepository.ScoredDocument;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * High-level RAG orchestration. Retrieves relevant context for a query,
 * stuffs it into a system prompt, and dispatches to the chat model.
 */
@Service
@RequiredArgsConstructor
public class RagService {

    private static final String SYSTEM_PROMPT = """
            You are a financial analysis assistant. Use ONLY the provided context
            to ground your answer. If the context is insufficient, say so.
            Always disclose that the answer is informational, not investment advice.
            """;

    private final Retriever retriever;
    private final ChatClient.Builder chatClientBuilder;

    /**
     * Run the full RAG pipeline: retrieve, build a grounded prompt, generate.
     *
     * @param question user question
     * @param symbol   optional ticker filter
     * @param k        number of context chunks to inject
     */
    public RagAnswer answer(String question, String symbol, int k) {
        List<ScoredDocument> hits = retriever.retrieve(question, symbol, k);
        String context = hits.stream()
                .map(h -> "- (sim=%.2f) %s".formatted(h.similarity(), h.document().content()))
                .collect(Collectors.joining("\n"));

        String userPrompt = """
                Context:
                %s

                Question: %s
                """.formatted(context.isBlank() ? "(no relevant context found)" : context, question);

        String generated = chatClientBuilder
                .defaultSystem(SYSTEM_PROMPT)
                .build()
                .prompt()
                .user(userPrompt)
                .call()
                .content();

        return new RagAnswer(generated, hits);
    }

    public record RagAnswer(String answer, List<ScoredDocument> citations) {
    }
}
