package com.torin.manager.jpa.port;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.torin.manager.dto.OperationStatus;
import com.torin.manager.jpa.entity.Operation;

public interface OperationPort {
    Optional<Operation> findById(UUID id);
    
    Optional<Operation> findActiveByHandlerId(Long handlerId);

    Optional<Operation> findActiveSession();

    Optional<Operation> findByIdForUpdate(UUID id);

    void persist(Operation operation);

    List<Operation> findExpiredOperationIdsByStatus(Collection<OperationStatus> statuses);
}
