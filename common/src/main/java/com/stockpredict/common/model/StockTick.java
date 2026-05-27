package com.stockpredict.common.model;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Real-time stock tick representing a single trade or quote update.
 *
 * @param symbol     Ticker symbol (e.g. "AAPL", "RELIANCE.NS").
 * @param price      Last traded / quote price.
 * @param volume     Trade volume since the previous tick.
 * @param bid        Current best bid price.
 * @param ask        Current best ask price.
 * @param timestamp  Event time (UTC).
 * @param source     Origin provider identifier.
 */
public record StockTick(
        String symbol,
        BigDecimal price,
        Long volume,
        BigDecimal bid,
        BigDecimal ask,
        Instant timestamp,
        String source
) {
}
