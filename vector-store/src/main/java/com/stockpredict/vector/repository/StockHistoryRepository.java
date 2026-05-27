package com.stockpredict.vector.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Persistence for OHLCV history that powers the prediction models.
 */
@Repository
public class StockHistoryRepository {

    private final JdbcTemplate jdbc;

    public StockHistoryRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void upsert(String symbol, Instant ts,
                       BigDecimal open, BigDecimal high, BigDecimal low,
                       BigDecimal close, Long volume) {
        jdbc.update("""
                        INSERT INTO stock_history (symbol, ts, open, high, low, close, volume)
                        VALUES (?, ?, ?, ?, ?, ?, ?)
                        ON CONFLICT (symbol, ts) DO UPDATE SET
                            open = EXCLUDED.open,
                            high = EXCLUDED.high,
                            low = EXCLUDED.low,
                            close = EXCLUDED.close,
                            volume = EXCLUDED.volume
                        """,
                symbol, java.sql.Timestamp.from(ts), open, high, low, close, volume);
    }

    /**
     * Returns the most recent {@code limit} closing prices, oldest-first.
     */
    public List<BigDecimal> recentCloses(String symbol, int limit) {
        return jdbc.query("""
                        SELECT close FROM stock_history
                        WHERE symbol = ?
                        ORDER BY ts DESC
                        LIMIT ?
                        """,
                (rs, rowNum) -> rs.getBigDecimal("close"),
                symbol, limit
        ).reversed();
    }
}
