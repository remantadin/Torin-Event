package com.torin.manager.event;

import java.time.Instant;
import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonProperty;

public record WorkerRegisteredEvent(
        @JsonProperty("EventId") UUID eventId,

        @JsonProperty("WorkerId") String workerId,

        @JsonProperty("Hostname") String hostname,

        @JsonProperty("Capacity") int capacity,

        @JsonProperty("OccurredAt") Instant occurredAt) {
}
