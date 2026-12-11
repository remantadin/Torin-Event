package com.torin.manager.command;

import java.util.UUID;

public record StopSessionCommand(
        UUID commandId,
        UUID operationId,
        String workerId) {

}
