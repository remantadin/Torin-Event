package com.torin.manager.jpa.adapter;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.torin.manager.dto.OperationStatus;
import com.torin.manager.jpa.entity.Operation;
import com.torin.manager.jpa.port.OperationPort;

public class NoOpOperationAdapter implements OperationPort {

    @Override
    public Optional<Operation> findById(UUID id) {
        return Optional.empty();
    }

    @Override
    public Optional<Operation> findActiveByHandlerId(Long handlerId) {
        return Optional.empty();
    }

    @Override
    public Optional<Operation> findByIdForUpdate(UUID id) {
        return Optional.empty();
    }

    @Override
    public List<Operation> findExpiredOperationIdsByStatus(Collection<OperationStatus> statuses) {
        return List.of();
    }

    @Override
    public Optional<Operation> findActiveSession() {
        return Optional.empty();
    }

    @Override
    public void persist(Operation operation) {
    }

}
