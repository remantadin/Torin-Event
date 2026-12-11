package com.torin.writer.event;

import tools.jackson.databind.JsonNode;

public record EventDto(EventType type, JsonNode payload) {
}
