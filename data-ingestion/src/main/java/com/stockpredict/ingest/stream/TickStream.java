package com.stockpredict.ingest.stream;

import com.stockpredict.common.model.StockTick;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

/**
 * Hot, multicasting in-memory tick bus. Producers publish via {@link #publish}
 * and consumers (websocket handlers, persistence sinks) subscribe to
 * {@link #flux}.
 */
@Component
public class TickStream {

    private final Sinks.Many<StockTick> sink = Sinks.many().multicast().directBestEffort();

    public void publish(StockTick tick) {
        sink.tryEmitNext(tick);
    }

    public Flux<StockTick> flux() {
        return sink.asFlux();
    }
}
