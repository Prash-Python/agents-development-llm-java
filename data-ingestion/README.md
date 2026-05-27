# data-ingestion

Real-time market data ingestion service.

## Responsibilities

1. Poll quote providers (Yahoo by default; Alpha Vantage / Finnhub
   pluggable via the `StockQuoteProvider` interface).
2. Publish each `StockTick` onto an in-process Reactor sink (`TickStream`).
3. Persist OHLCV history to Postgres via the `vector-store` module.
4. Expose `GET /api/v1/ticks` as Server-Sent Events for live consumers.

## Streaming endpoint

```
curl -N "http://localhost:8081/api/v1/ticks?symbol=AAPL"
```

## Configuration

| Property                        | Default                                  |
| ------------------------------- | ---------------------------------------- |
| `stocks.symbols`                | `AAPL,MSFT,GOOGL,TSLA,RELIANCE.NS`       |
| `stocks.poll.delay-ms`          | `15000`                                  |
| `stocks.yahoo.base-url`         | `https://query1.finance.yahoo.com`       |

## Replacing the polling job with a true stream

To switch to a websocket feed (e.g. Finnhub), implement
`StockQuoteProvider` with a streaming flux and remove `QuotePollingJob`.
The downstream `TickStream` contract stays unchanged.
