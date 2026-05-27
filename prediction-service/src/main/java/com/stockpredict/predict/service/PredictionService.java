package com.stockpredict.predict.service;

import com.stockpredict.common.error.ServiceException;
import com.stockpredict.common.model.PredictionRequest;
import com.stockpredict.common.model.PredictionResponse;
import com.stockpredict.common.model.PredictionResponse.ForecastPoint;
import com.stockpredict.predict.model.Forecaster;
import com.stockpredict.vector.repository.StockHistoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * Coordinates the prediction pipeline:
 *
 * <ol>
 *   <li>Pull recent closes from {@link StockHistoryRepository}.</li>
 *   <li>Run the {@link Forecaster}.</li>
 *   <li>Optionally call the rag-engine to generate a human-readable narrative
 *       grounded on retrieved context.</li>
 * </ol>
 */
@Service
@RequiredArgsConstructor
public class PredictionService {

    private static final int HISTORY_WINDOW = 90;

    private final StockHistoryRepository historyRepository;
    private final Forecaster forecaster;

    @Autowired(required = false)
    private WebClient.Builder webClientBuilder;

    public PredictionResponse predict(PredictionRequest req) {
        List<BigDecimal> closes = historyRepository.recentCloses(req.symbol(), HISTORY_WINDOW);
        if (closes.isEmpty()) {
            throw new ServiceException("NO_HISTORY", "No stored history for " + req.symbol());
        }
        BigDecimal current = closes.get(closes.size() - 1);

        List<ForecastPoint> trajectory = forecaster.forecast(closes, req.horizonDays());
        double confidence = computeConfidence(closes);

        String narrative = req.includeRag()
                ? Optional.ofNullable(askRagNarrative(req.symbol(), current, trajectory)).orElse("")
                : "";

        return new PredictionResponse(
                req.symbol(),
                current,
                trajectory,
                confidence,
                forecaster.modelName(),
                narrative,
                Instant.now()
        );
    }

    /**
     * Confidence proxy: 1 - normalized stddev of returns, clamped to [0.1, 0.95].
     */
    private double computeConfidence(List<BigDecimal> closes) {
        if (closes.size() < 2) return 0.1;
        double[] returns = new double[closes.size() - 1];
        for (int i = 1; i < closes.size(); i++) {
            double prev = closes.get(i - 1).doubleValue();
            double curr = closes.get(i).doubleValue();
            returns[i - 1] = prev == 0.0 ? 0.0 : (curr - prev) / prev;
        }
        double mean = 0.0;
        for (double r : returns) mean += r;
        mean /= returns.length;
        double var = 0.0;
        for (double r : returns) var += (r - mean) * (r - mean);
        double std = Math.sqrt(var / returns.length);
        return Math.max(0.1, Math.min(0.95, 1.0 - std * 10.0));
    }

    private String askRagNarrative(String symbol, BigDecimal current, List<ForecastPoint> traj) {
        if (webClientBuilder == null) return null;
        try {
            String question = """
                    Summarize the outlook for %s. Current price is %s, the model projects
                    %d points with the last predicted around %s. Include 2-3 risk factors.
                    """.formatted(symbol, current, traj.size(),
                    traj.isEmpty() ? "n/a" : traj.get(traj.size() - 1).predictedPrice());

            return webClientBuilder.build().post()
                    .uri("http://rag-engine:8082/api/v1/rag/query")
                    .bodyValue(java.util.Map.of("question", question, "symbol", symbol, "k", 5))
                    .retrieve()
                    .bodyToMono(java.util.Map.class)
                    .map(m -> String.valueOf(m.get("answer")))
                    .onErrorReturn("")
                    .block();
        } catch (Exception e) {
            return null;
        }
    }
}
