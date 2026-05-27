package com.stockpredict.ingest.provider;

import com.stockpredict.common.model.StockTick;
import reactor.core.publisher.Mono;

/**
 * Strategy abstraction so we can swap Yahoo / Alpha Vantage / Finnhub /
 * a fake in-memory provider without touching the ingestion pipeline.
 */
public interface StockQuoteProvider {

    /**
     * Fetch a single latest tick.
     */
    Mono<StockTick> latestQuote(String symbol);

    /**
     * Provider identifier used for logging and the {@link StockTick#source()} field.
     */
    String name();
}
