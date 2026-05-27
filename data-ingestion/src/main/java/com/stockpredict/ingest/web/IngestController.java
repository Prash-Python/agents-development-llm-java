package com.stockpredict.ingest.web;

import com.stockpredict.common.model.StockTick;
import com.stockpredict.ingest.stream.TickStream;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/v1/ticks")
@RequiredArgsConstructor
public class IngestController {

    private final TickStream stream;

    /**
     * Server-Sent Events stream of live ticks, optionally filtered by symbol.
     */
    @GetMapping(produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<StockTick> live(@RequestParam(required = false) String symbol) {
        return stream.flux()
                .filter(t -> symbol == null || symbol.equalsIgnoreCase(t.symbol()));
    }
}
