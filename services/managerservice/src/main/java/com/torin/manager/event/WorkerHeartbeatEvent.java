package com.torin.manager.event;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.torin.manager.dto.HandlerLease;

public record WorkerHeartbeatEvent(
                @JsonProperty("EventId") UUID eventId,
                @JsonProperty("WorkerId") String workerId,
                @JsonProperty("Handlers") List<HandlerLease> handlers,
                @JsonProperty("OccurredAt") Instant occurredAt) {
}
