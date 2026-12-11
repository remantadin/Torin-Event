package com.torin.manager.command;

import java.util.UUID;

public record ResponseSessionCommand(
        UUID commandId,
        UUID operationId,
        String workerId,
        String type,
        String value) {

}
