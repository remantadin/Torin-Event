package com.torin.manager.jpa.adapter;

import com.torin.manager.jpa.entity.OutboxMessage;
import com.torin.manager.jpa.port.OutboxPort;

import jakarta.persistence.EntityManager;

public class OutboxAdapter implements OutboxPort {

    private final EntityManager entityManager;
    
    public OutboxAdapter(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public void persist(OutboxMessage outboxMessage) {
        entityManager.persist(outboxMessage);
    }
}
