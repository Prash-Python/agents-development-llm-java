package com.stockpredict.common.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

/**
 * Request to project a Systematic Investment Plan (SIP).
 *
 * @param fundSymbol            Mutual-fund / ETF / index ticker.
 * @param monthlyContribution   Recurring monthly investment amount.
 * @param durationMonths        Total SIP duration.
 * @param expectedAnnualReturn  Optional override; if null, predicted from history.
 */
public record SipRequest(
        @NotBlank String fundSymbol,
        @Positive BigDecimal monthlyContribution,
        @Min(1) int durationMonths,
        BigDecimal expectedAnnualReturn
) {
}
