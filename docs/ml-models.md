# ML Models

## 1. Transformer forecaster

Used by `prediction-service`. The default implementation
(`TransformerForecaster`) is a self-contained Java forward pass:

1. Z-score normalize the recent closes.
2. Add positional + value embeddings.
3. Run one block of multi-head self-attention (`HEADS=4`, `D_MODEL=16`).
4. Project the final summary token to a horizon trajectory.
5. De-normalize and add empirical `+/- 2σ` bands.

This guarantees the service starts with **no model files on disk** and
gives sensible forecasts. It is *not* a state-of-the-art model.

### Replacing it with a real Transformer

1. Train an Informer / Time-Series Transformer in PyTorch on your data.
2. Export to ONNX.
3. Implement a new `Forecaster`:

   ```java
   @Component
   @Primary
   public class OnnxForecaster implements Forecaster {
       // load model with DJL Criteria + onnxruntime engine
   }
   ```

4. Mark the new bean `@Primary` (or remove the existing one). No other
   code changes required.

## 2. Embedding model

Used by `rag-engine`. We default to `nomic-embed-text` running in
Ollama: it is open-source, 768-dimensional, runs on CPU, and matches
the `VECTOR(768)` column in the pgvector schema.

To switch:

| Choice                      | Action                                                                 |
| --------------------------- | ---------------------------------------------------------------------- |
| OpenAI `text-embedding-3-*` | Replace the Spring AI starter with `spring-ai-openai-spring-boot-starter`, update the `VECTOR(...)` dim. |
| HuggingFace local           | Add `spring-ai-transformers-spring-boot-starter` and load a sentence-transformers model. |
| Cohere                      | Use `spring-ai-cohere-spring-boot-starter`.                             |

Always update the migration `V1__init_pgvector.sql` so `VECTOR(N)`
matches the new dimension, then re-create the index.

## 3. Chat model

Used by `rag-engine` for narrative generation. Default `llama3.1:8b`
under Ollama. Any Spring AI chat client (OpenAI, Anthropic, Bedrock,
Vertex) is a drop-in replacement.
