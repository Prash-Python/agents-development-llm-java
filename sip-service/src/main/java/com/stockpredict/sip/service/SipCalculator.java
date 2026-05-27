package com.stockpredict.sip.service;

import com.stockpredict.common.error.ServiceException;
import com.stockpredict.common.model.SipRequest;
import com.stockpredict.common.model.SipResponse;
import com.stockpredict.common.model.SipResponse.MonthlyPoint;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Computes Systematic Investment Plan (SIP) projections.
 *
 * <p>The expected annual return can either be supplied explicitly in the
 * request, or derived by calling the prediction-service for a long-horizon
 * forecast and taking the implied CAGR.
 */
@Service
@RequiredArgsConstructor
public class SipCalculator {

    /**
     * Width of the pessimistic / optimistic band, applied symmetrically
     * to the projected future value.
     */
    private static final BigDecimal BAND_FACTOR = new BigDecimal("0.30");

    private final WebClient.Builder webClientBuilder;

    @Value("${sip.prediction.base-url:http://prediction-service:8083}")
    private String predictionBaseUrl;

    public SipResponse project(SipRequest req) {
        BigDecimal annualReturn = req.expectedAnnualReturn() != null
                ? req.expectedAnnualReturn()
                : impliedAnnualReturnFromPrediction(req.fundSymbol());

        BigDecimal monthlyRate = annualReturn.divide(BigDecimal.valueOf(12), 8, RoundingMode.HALF_UP);

        List<MonthlyPoint> schedule = new ArrayList<>(req.durationMonths());
        BigDecimal nav = BigDecimal.ONE;
        BigDecimal portfolio = BigDecimal.ZERO;
        BigDecimal totalInvested = BigDecimal.ZERO;

        for (int m = 1; m <= req.durationMonths(); m++) {
            // Compound NAV first, then add this month's contribution at end-of-month NAV.
            nav = nav.multiply(BigDecimal.ONE.add(monthlyRate));
            portfolio = portfolio.multiply(BigDecimal.ONE.add(monthlyRate))
                    .add(req.monthlyContribution());
            totalInvested = totalInvested.add(req.monthlyContribution());
            schedule.add(new MonthlyPoint(
                    m,
                    req.monthlyContribution(),
                    nav.setScale(6, RoundingMode.HALF_UP),
                    portfolio.setScale(2, RoundingMode.HALF_UP)
            ));
        }

        BigDecimal projected = portfolio.setScale(2, RoundingMode.HALF_UP);
        BigDecimal pessimistic = projected.multiply(BigDecimal.ONE.subtract(BAND_FACTOR))
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal optimistic = projected.multiply(BigDecimal.ONE.add(BAND_FACTOR))
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal returnPct = projected.subtract(totalInvested)
                .divide(totalInvested, 6, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100))
                .setScale(2, RoundingMode.HALF_UP);

        String narrative = "Investing %s for %d months at ~%.2f%% p.a. yields a projected %s (range %s — %s)."
                .formatted(req.monthlyContribution(), req.durationMonths(),
                        annualReturn.multiply(BigDecimal.valueOf(100)).doubleValue(),
                        projected, pessimistic, optimistic);

        return new SipResponse(req.fundSymbol(), totalInvested, projected, returnPct,
                pessimistic, optimistic, schedule, narrative);
    }

    /**
     * Calls the prediction-service for a 1-year forecast and converts
     * {@code (predicted/current)} into an annual return.
     */
    @SuppressWarnings("unchecked")
    private BigDecimal impliedAnnualReturnFromPrediction(String fundSymbol) {
        try {
            Map<String, Object> body = webClientBuilder.build().post()
                    .uri(predictionBaseUrl + "/api/v1/predict")
                    .bodyValue(Map.of("symbol", fundSymbol, "horizonDays", 252, "includeRag", false))
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();

            if (body == null) {
                throw new ServiceException("PREDICTION_EMPTY", "Prediction service returned no body");
            }
            Number current = (Number) body.get("currentPrice");
            List<Map<String, Object>> forecast = (List<Map<String, Object>>) body.get("forecast");
            if (current == null || forecast == null || forecast.isEmpty()) {
                return new BigDecimal("0.10"); // fallback 10% p.a.
            }
            Number predicted = (Number) forecast.get(forecast.size() - 1).get("predictedPrice");
            double cur = current.doubleValue();
            double pred = predicted == null ? cur : predicted.doubleValue();
            double ret = cur == 0.0 ? 0.10 : (pred - cur) / cur;
            return BigDecimal.valueOf(ret).setScale(6, RoundingMode.HALF_UP);
        } catch (ServiceException e) {
            throw e;
        } catch (Exception e) {
            // Don't fail the whole request if the prediction-service is down.
            return new BigDecimal("0.10");
        }
    }
}
