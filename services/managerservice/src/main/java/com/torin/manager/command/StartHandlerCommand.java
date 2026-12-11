package com.torin.manager.command;

import java.util.UUID;

public record StartHandlerCommand(
        UUID commandId,
        UUID operationId,
        Long handlerId,
        String workerId) {
}
