package com.torin.manager.event;

import java.time.Instant;

public record WriterMetricEvent(
        String writerId,
        Long totalMessages,
        Long totalErrors,
        Instant lastUpdate) {

}
