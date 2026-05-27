package com.stockpredict.predict.web;

import com.stockpredict.common.model.PredictionRequest;
import com.stockpredict.common.model.PredictionResponse;
import com.stockpredict.predict.service.PredictionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/predict")
@RequiredArgsConstructor
public class PredictionController {

    private final PredictionService service;

    /**
     * Forecast price trajectory for a single ticker.
     */
    @PostMapping
    public PredictionResponse predict(@RequestBody @Valid PredictionRequest req) {
        return service.predict(req);
    }
}
