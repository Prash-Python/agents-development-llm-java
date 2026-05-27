# common

Shared library used by every other module. Contains:

- **Domain records**: `StockTick`, `PredictionRequest`, `PredictionResponse`,
  `SipRequest`, `SipResponse`, `RagDocument`.
- **Error model**: `ApiError`, `ServiceException`.
- **Utilities**: `VectorMath` (cosine similarity, L2 normalize).

This module is dependency-free at runtime beyond Spring Boot starter +
Jackson JSR-310. It MUST stay free of business logic — keep it boring.
