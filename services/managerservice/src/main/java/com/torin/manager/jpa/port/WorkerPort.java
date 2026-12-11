package com.torin.manager.jpa.port;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import com.torin.manager.dto.WorkerStatus;
import com.torin.manager.jpa.entity.Worker;

public interface WorkerPort {

    void persist(Worker worker);

    Optional<Worker> acquireWorker();

    Optional<Worker> findByWorkerIdForUpdate(String id);

    List<Worker> findByStatusAndLastHeartbeatBefore(WorkerStatus status, Instant deadline);

    long countByStatus(WorkerStatus status);
}
