package com.torin.manager.jpa.adapter;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.torin.manager.dto.OperationStatus;
import com.torin.manager.dto.OperationType;
import com.torin.manager.jpa.entity.Operation;
import com.torin.manager.jpa.port.OperationPort;
import com.torin.manager.jpa.repository.OperationRepository;

import jakarta.persistence.EntityManager;

public class OperationAdapter implements OperationPort {
    private final OperationRepository operationRepository;
    private final EntityManager entityManager;
    private final List<OperationStatus> activeStatuses = List.of(OperationStatus.CANCELLING, OperationStatus.RUNNING);

    public OperationAdapter(OperationRepository operationRepository, EntityManager entityManager) {
        this.operationRepository = operationRepository;
        this.entityManager = entityManager;
    }

    @Override
    public Optional<Operation> findById(UUID id) {
        return operationRepository.findById(id);
    }

    @Override
    public Optional<Operation> findActiveByHandlerId(Long handlerId) {
        return operationRepository.findFirstByHandlerIdAndStatusIn(handlerId, activeStatuses);
    }

    @Override
    public Optional<Operation> findByIdForUpdate(UUID id) {
        return operationRepository.findByIdForUpdate(id);
    }

    @Override
    public List<Operation> findExpiredOperationIdsByStatus(Collection<OperationStatus> statuses) {
        return operationRepository
                .findExpiredOperationIdsByStatus(statuses.stream().map(OperationStatus::name).toList());
    }

    @Override
    public Optional<Operation> findActiveSession() {
        return operationRepository.findFirstByTypeAndStatusIn(OperationType.CREATE_SESSION, activeStatuses);
    }

    @Override
    public void persist(Operation operation) {
        entityManager.persist(operation);
    }

}
