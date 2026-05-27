package com.stockpredict.common.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/**
 * Request to predict the price/performance of a stock for a given horizon.
 *
 * @param symbol       Ticker symbol.
 * @param horizonDays  Number of days into the future to forecast (1..365).
 * @param includeRag   Whether to enrich the model context with RAG retrieval.
 */
public record PredictionRequest(
        @NotBlank String symbol,
        @Min(1) int horizonDays,
        boolean includeRag
) {
}
