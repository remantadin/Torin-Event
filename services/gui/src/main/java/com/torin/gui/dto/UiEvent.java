package com.torin.gui.dto;

import tools.jackson.databind.JsonNode;

public record UiEvent(
                String type,
                JsonNode data) {
}
