package com.torin.manager.jpa.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.torin.manager.dto.WorkerStatus;
import com.torin.manager.jpa.entity.Worker;

import jakarta.persistence.LockModeType;

public interface WorkerRepository extends JpaRepository<Worker, String> {

    @Query(value = """
                SELECT *
                FROM base_handler.workers
                WHERE status = 'ONLINE'
                AND active_handlers < capacity
                ORDER BY active_handlers ASC
                LIMIT 1
                FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    Optional<Worker> acquireWorker();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT w FROM Worker w WHERE w.workerId = :workerId
            """)
    Optional<Worker> findByWorkerIdForUpdate(@Param("workerId") String workerId);

    List<Worker> findByStatusAndLastHeartbeatBefore(
            WorkerStatus status,
            Instant deadline);

    long countByStatus(WorkerStatus status);
}
