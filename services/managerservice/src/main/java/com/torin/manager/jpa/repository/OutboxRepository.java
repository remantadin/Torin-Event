package com.torin.manager.jpa.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.torin.manager.jpa.entity.OutboxMessage;

public interface OutboxRepository extends JpaRepository<OutboxMessage, UUID> {
    
}
