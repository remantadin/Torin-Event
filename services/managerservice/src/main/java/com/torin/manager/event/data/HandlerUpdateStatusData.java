package com.torin.manager.event.data;

import java.util.List;

public record HandlerUpdateStatusData(String workerId, List<Long> handlerIds) {
    public HandlerUpdateStatusData {
        handlerIds = List.copyOf(handlerIds);
    }
}
