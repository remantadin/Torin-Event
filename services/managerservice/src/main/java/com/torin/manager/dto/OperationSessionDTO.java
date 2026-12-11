package com.torin.manager.dto;

import java.util.UUID;

import tools.jackson.databind.JsonNode;

public record OperationSessionDTO(
                UUID operationId,
                JsonNode sessionConfig,
                String stage,
                String message) {
}