# sip-service

SIP (Systematic Investment Plan) calculator and projection engine.

## What it does

Given a fund symbol, monthly contribution, and duration, the service:

1. Determines the **expected annual return** — either from the request
   (`expectedAnnualReturn`) or by calling the prediction-service for a
   long-horizon forecast and taking the implied CAGR.
2. Walks the SIP month-by-month:
   `nav_t = nav_{t-1} * (1 + r_monthly)`
3. Returns:
   - the full month-by-month schedule,
   - total invested,
   - projected, pessimistic (-30%) and optimistic (+30%) future values,
   - a one-line performance narrative.

## Endpoint

```
POST /api/v1/sip/project
{
  "fundSymbol": "RELIANCE.NS",
  "monthlyContribution": 5000,
  "durationMonths": 60,
  "expectedAnnualReturn": null
}
```

## Notes

- The pessimistic / optimistic bands are deliberately wide because SIP
  outcomes are highly path-dependent. Replace `BAND_FACTOR` in
  `SipCalculator` with a Monte-Carlo block-bootstrap if you need more
  rigorous tail estimates.
- The service is **stateless** — no SIP-specific tables are created. It
  consumes the prediction-service over HTTP.
