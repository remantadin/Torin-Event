package com.torin.manager.event;

import java.util.UUID;

import com.fasterxml.jackson.annotation.JsonProperty;

public record SessionEvent(
                @JsonProperty("EventId") UUID eventId,
                @JsonProperty("OperationId") UUID operationId,
                @JsonProperty("Type") SessionEventType type,
                @JsonProperty("Stage") SessionStage stage,
                @JsonProperty("Message") String message) {
}
