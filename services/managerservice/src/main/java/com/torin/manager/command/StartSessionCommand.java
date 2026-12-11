package com.torin.manager.command;

import java.util.UUID;

public record StartSessionCommand(
        UUID commandId,
        UUID operationId,
        String workerId,
        String apiId,
        String hash,
        String phone,
        Boolean withQR) {

}
