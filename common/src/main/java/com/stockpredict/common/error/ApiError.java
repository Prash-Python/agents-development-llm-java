package com.stockpredict.common.error;

import java.time.Instant;

/**
 * Uniform error envelope returned by all REST modules.
 */
public record ApiError(
        int status,
        String code,
        String message,
        String path,
        Instant timestamp
) {
}
