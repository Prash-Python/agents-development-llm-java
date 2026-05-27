package com.stockpredict.gateway.web;

import com.stockpredict.common.model.PredictionRequest;
import com.stockpredict.common.model.PredictionResponse;
import com.stockpredict.common.model.SipRequest;
import com.stockpredict.common.model.SipResponse;
import com.stockpredict.common.model.StockTick;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Map;

/**
 * Single ingress for all client traffic. Fans out to the underlying services
 * over HTTP without holding any business logic of its own.
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class GatewayController {

    private final WebClient.Builder builder;

    @Value("${gateway.ingest-url:http://data-ingestion:8081}")
    private String ingestUrl;
    @Value("${gateway.predict-url:http://prediction-service:8083}")
    private String predictUrl;
    @Value("${gateway.sip-url:http://sip-service:8084}")
    private String sipUrl;
    @Value("${gateway.rag-url:http://rag-engine:8082}")
    private String ragUrl;

    @GetMapping(path = "/ticks", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<StockTick> ticks(@RequestParam(required = false) String symbol) {
        return builder.build().get()
                .uri(ingestUrl + "/api/v1/ticks" + (symbol == null ? "" : "?symbol=" + symbol))
                .retrieve()
                .bodyToFlux(StockTick.class);
    }

    @PostMapping("/predict")
    public Mono<PredictionResponse> predict(@RequestBody PredictionRequest req) {
        return builder.build().post()
                .uri(predictUrl + "/api/v1/predict")
                .bodyValue(req)
                .retrieve()
                .bodyToMono(PredictionResponse.class);
    }

    @PostMapping("/sip/project")
    public Mono<SipResponse> sip(@RequestBody SipRequest req) {
        return builder.build().post()
                .uri(sipUrl + "/api/v1/sip/project")
                .bodyValue(req)
                .retrieve()
                .bodyToMono(SipResponse.class);
    }

    @PostMapping("/rag/query")
    public Mono<Map> rag(@RequestBody Map<String, Object> body) {
        return builder.build().post()
                .uri(ragUrl + "/api/v1/rag/query")
                .bodyValue(body)
                .retrieve()
                .bodyToMono(Map.class);
    }

    @PostMapping("/rag/documents")
    public Mono<Map> ingestDoc(@RequestBody Map<String, Object> body) {
        return builder.build().post()
                .uri(ragUrl + "/api/v1/rag/documents")
                .bodyValue(body)
                .retrieve()
                .bodyToMono(Map.class);
    }
}
