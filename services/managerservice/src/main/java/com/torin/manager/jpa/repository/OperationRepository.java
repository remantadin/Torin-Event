package com.torin.manager.jpa.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.torin.manager.dto.OperationStatus;
import com.torin.manager.dto.OperationType;
import com.torin.manager.jpa.entity.Operation;

import jakarta.persistence.LockModeType;

public interface OperationRepository extends JpaRepository<Operation, UUID> {

    Optional<Operation> findFirstByHandlerIdAndStatusIn(Long handlerId, Collection<OperationStatus> statuses);

    @Query("""
                SELECT o
            FROM Operation o
            WHERE o.id = :id
                """)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Operation> findByIdForUpdate(@Param("id") UUID id);

    @Query(value = """
            SELECT *
            FROM base_handler.operations
            WHERE status IN (:statuses)
            AND deadline_at < now()
            ORDER BY deadline_at ASC
            LIMIT 100
            FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    List<Operation> findExpiredOperationIdsByStatus(@Param("statuses") Collection<String> statuses);

    Optional<Operation> findFirstByTypeAndStatusIn(OperationType type, Collection<OperationStatus> statuses);
}
