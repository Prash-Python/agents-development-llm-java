# prediction-service

Transformer-based stock forecasting service.

## Algorithm

`TransformerForecaster` is a self-contained encoder-only Transformer
forward-pass (positional embedding → multi-head self attention →
horizon projection) implemented in pure Java so the service has zero
runtime model-loading dependencies. For production accuracy:

1. Train an Informer / Time-Series Transformer in PyTorch.
2. Export to ONNX.
3. Drop a new `OnnxForecaster implements Forecaster` that loads the model
   via DJL (`ai.djl:api` + `ai.djl.onnxruntime:onnxruntime-engine`).

The `Forecaster` interface stays the same so nothing else has to change.

## Endpoint

```
POST /api/v1/predict
{
  "symbol": "AAPL",
  "horizonDays": 14,
  "includeRag": true
}
```

Response contains the current price, daily forecast points with
`+/- 2σ` confidence bands, model name, and an optional RAG-grounded
narrative.

## Tunables

| Constant         | Where                       | Meaning                                |
| ---------------- | --------------------------- | -------------------------------------- |
| `HISTORY_WINDOW` | `PredictionService`         | Number of past closes used as input.   |
| `D_MODEL`        | `TransformerForecaster`     | Embedding dimension of the encoder.    |
| `HEADS`          | `TransformerForecaster`     | Number of attention heads.             |
