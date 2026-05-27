package com.stockpredict.ingest.scheduler;

import com.stockpredict.ingest.provider.StockQuoteProvider;
import com.stockpredict.ingest.stream.TickStream;
import com.stockpredict.vector.repository.StockHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Periodically polls each watched symbol and pushes ticks into
 * {@link TickStream} while persisting them to history.
 *
 * <p>For true streaming providers, replace this scheduler with a websocket
 * subscriber — the {@link TickStream} contract stays the same.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class QuotePollingJob {

    private final StockQuoteProvider provider;
    private final TickStream stream;
    private final StockHistoryRepository historyRepository;

    @Value("${stocks.symbols:AAPL,MSFT,GOOGL,TSLA,RELIANCE.NS}")
    private List<String> symbols;

    @Scheduled(fixedDelayString = "${stocks.poll.delay-ms:15000}")
    public void poll() {
        symbols.forEach(symbol ->
                provider.latestQuote(symbol)
                        .subscribe(tick -> {
                            stream.publish(tick);
                            historyRepository.upsert(
                                    tick.symbol(), tick.timestamp(),
                                    tick.price(), tick.price(), tick.price(), tick.price(),
                                    tick.volume() == null ? 0L : tick.volume());
                            log.debug("Ingested tick {} @ {}", tick.symbol(), tick.price());
                        })
        );
    }
}
