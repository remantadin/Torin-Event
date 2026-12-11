package com.torin.manager.command;

import java.util.UUID;

public record StopHandlerCommand(
        UUID commandId,
        UUID operationId,
        Long handlerId,
        String workerId) {
}
