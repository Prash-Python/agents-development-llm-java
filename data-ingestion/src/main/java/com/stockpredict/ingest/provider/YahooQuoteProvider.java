package com.stockpredict.ingest.provider;

import com.fasterxml.jackson.databind.JsonNode;
import com.stockpredict.common.error.ServiceException;
import com.stockpredict.common.model.StockTick;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Pulls the latest quote from Yahoo Finance's public chart endpoint.
 * Used as the default provider; no API key required.
 */
@Slf4j
@Component
public class YahooQuoteProvider implements StockQuoteProvider {

    private final WebClient client;

    public YahooQuoteProvider(WebClient.Builder builder,
                              @Value("${stocks.yahoo.base-url:https://query1.finance.yahoo.com}") String baseUrl) {
        this.client = builder.baseUrl(baseUrl).build();
    }

    @Override
    public Mono<StockTick> latestQuote(String symbol) {
        return client.get()
                .uri(uri -> uri.path("/v8/finance/chart/{sym}")
                        .queryParam("interval", "1m")
                        .queryParam("range", "1d")
                        .build(symbol))
                .retrieve()
                .bodyToMono(JsonNode.class)
                .map(json -> parse(symbol, json))
                .doOnError(err -> log.warn("Yahoo quote fetch failed for {}: {}", symbol, err.getMessage()))
                .onErrorResume(err -> Mono.empty());
    }

    private StockTick parse(String symbol, JsonNode root) {
        JsonNode result = root.path("chart").path("result");
        if (!result.isArray() || result.isEmpty()) {
            throw new ServiceException("YAHOO_EMPTY", "No data for " + symbol);
        }
        JsonNode meta = result.get(0).path("meta");
        BigDecimal price = new BigDecimal(meta.path("regularMarketPrice").asText("0"));
        long volume = meta.path("regularMarketVolume").asLong(0L);
        return new StockTick(symbol, price, volume, price, price, Instant.now(), name());
    }

    @Override
    public String name() {
        return "yahoo";
    }
}
