package com.torin.manager.jpa.adapter;

import com.torin.manager.jpa.entity.OutboxMessage;
import com.torin.manager.jpa.port.OutboxPort;

public class NoOpOutboxAdapter implements OutboxPort {

    @Override
    public void persist(OutboxMessage outboxMessage) {
    }
    
}
