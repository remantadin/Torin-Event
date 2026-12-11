package com.torin.manager.event;

import java.time.Instant;
import java.util.UUID;

public record WriterHeartbeatEvent(
        UUID eventId,
        String writerId,
        Instant occurredAt) {
}
