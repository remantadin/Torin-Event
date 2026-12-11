package com.torin.manager.event.data;

import java.util.List;

public record WorkerLostData(String workerId, List<Long> lostHandlerId){
    public WorkerLostData {
        lostHandlerId = List.copyOf(lostHandlerId);
    }
}
