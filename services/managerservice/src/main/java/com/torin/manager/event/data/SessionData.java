package com.torin.manager.event.data;

import java.util.UUID;

public record SessionData(
                UUID operationId,
                String stage,
                String message) {

}
