package com.torin.writer.event;

import java.time.Instant;

public record MetricEvent(
        String writerId,
        Long totalMessages,
        Long totalErrors,
        Instant lastUpdate) {
}
