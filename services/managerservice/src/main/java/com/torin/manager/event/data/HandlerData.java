package com.torin.manager.event.data;

import java.util.UUID;

public record HandlerData(Long handlerId, UUID operationId, String workerId, String message) {
    
}
