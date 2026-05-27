package com.stockpredict.sip.web;

import com.stockpredict.common.model.SipRequest;
import com.stockpredict.common.model.SipResponse;
import com.stockpredict.sip.service.SipCalculator;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/sip")
@RequiredArgsConstructor
public class SipController {

    private final SipCalculator calculator;

    @PostMapping("/project")
    public SipResponse project(@RequestBody @Valid SipRequest req) {
        return calculator.project(req);
    }
}
