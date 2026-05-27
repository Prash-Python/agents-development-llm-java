package com.stockpredict.common.model;

import java.math.BigDecimal;
import java.util.List;

/**
 * Result of a SIP projection: schedule, totals, and a model-driven performance band.
 */
public record SipResponse(
        String fundSymbol,
        BigDecimal totalInvested,
        BigDecimal projectedValue,
        BigDecimal projectedReturnPct,
        BigDecimal pessimisticValue,
        BigDecimal optimisticValue,
        List<MonthlyPoint> schedule,
        String narrative
) {
    public record MonthlyPoint(
            int monthIndex,
            BigDecimal contribution,
            BigDecimal navEstimate,
            BigDecimal portfolioValue
    ) {
    }
}
