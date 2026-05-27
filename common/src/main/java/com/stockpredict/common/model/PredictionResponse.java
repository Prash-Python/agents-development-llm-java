package com.stockpredict.common.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Output of a prediction request. Contains the current quote, the forecast
 * trajectory, model confidence, and an optional RAG-grounded narrative.
 */
public record PredictionResponse(
        String symbol,
        BigDecimal currentPrice,
        List<ForecastPoint> forecast,
        double confidence,
        String modelName,
        String narrative,
        Instant generatedAt
) {
    public record ForecastPoint(
            Instant date,
            BigDecimal predictedPrice,
            BigDecimal lowerBound,
            BigDecimal upperBound
    ) {
    }
}
