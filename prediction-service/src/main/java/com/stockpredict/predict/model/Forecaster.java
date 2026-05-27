package com.stockpredict.predict.model;

import com.stockpredict.common.model.PredictionResponse.ForecastPoint;

import java.math.BigDecimal;
import java.util.List;

/**
 * Strategy abstraction for forecasting models. Lets us swap a pure-Java
 * transformer for an ONNX-backed DJL model without touching the service.
 */
public interface Forecaster {

    /**
     * Produce a daily forecast for {@code horizonDays} starting from {@code now}.
     *
     * @param history     past closing prices, oldest-first
     * @param horizonDays number of days into the future
     * @return list of forecasted points, length == horizonDays
     */
    List<ForecastPoint> forecast(List<BigDecimal> history, int horizonDays);

    /**
     * Identifier surfaced in {@code PredictionResponse.modelName()}.
     */
    String modelName();
}
