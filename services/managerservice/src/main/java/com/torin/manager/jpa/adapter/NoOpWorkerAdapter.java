package com.torin.manager.jpa.adapter;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import com.torin.manager.dto.WorkerStatus;
import com.torin.manager.jpa.entity.Worker;
import com.torin.manager.jpa.port.WorkerPort;

public class NoOpWorkerAdapter implements WorkerPort {

    @Override
    public Optional<Worker> acquireWorker() {
        return Optional.empty();
    }

    @Override
    public Optional<Worker> findByWorkerIdForUpdate(String id) {
        return Optional.empty();
    }

    @Override
    public List<Worker> findByStatusAndLastHeartbeatBefore(WorkerStatus status, Instant deadline) {
        return List.of();
    }

    @Override
    public long countByStatus(WorkerStatus status) {
        return 0;
    }

    @Override
    public void persist(Worker worker) {
    }
    
}
