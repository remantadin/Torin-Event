package com.torin.manager.event;

import java.time.Instant;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonProperty;

public record HandlerStoppedEvent(
        @JsonProperty("EventId") UUID eventId,
        @JsonProperty("OperationId") UUID operationId,
        @JsonProperty("HandlerId") Long handlerId,
        @JsonProperty("WorkerId") String workerId,
        @JsonProperty("OccurredAt") Instant occurredAt) {
}
