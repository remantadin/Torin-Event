package com.torin.manager.jpa.adapter;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import com.torin.manager.dto.WorkerStatus;
import com.torin.manager.jpa.entity.Worker;
import com.torin.manager.jpa.port.WorkerPort;
import com.torin.manager.jpa.repository.WorkerRepository;

import jakarta.persistence.EntityManager;

public class WorkerAdapter implements WorkerPort {
    private final WorkerRepository workerRepository;
    private final EntityManager entityManager;

    public WorkerAdapter(WorkerRepository workerRepository, EntityManager entityManager) {
        this.workerRepository = workerRepository;
        this.entityManager = entityManager;
    }

    @Override
    public Optional<Worker> acquireWorker() {
        return workerRepository.acquireWorker();
    }

    @Override
    public Optional<Worker> findByWorkerIdForUpdate(String id) {
        return workerRepository.findByWorkerIdForUpdate(id);
    }

    @Override
    public List<Worker> findByStatusAndLastHeartbeatBefore(WorkerStatus status, Instant deadline) {
        return workerRepository.findByStatusAndLastHeartbeatBefore(status, deadline);
    }

    @Override
    public long countByStatus(WorkerStatus status) {
        return workerRepository.countByStatus(status);
    }

    @Override
    public void persist(Worker worker) {
        entityManager.persist(worker);
    }

}
