package com.torin.manager.jpa.port;

import com.torin.manager.jpa.entity.OutboxMessage;

public interface OutboxPort {
    void persist(OutboxMessage outboxMessage);
}
