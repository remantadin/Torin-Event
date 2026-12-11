package com.torin.manager.jpa.adapter;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import com.torin.manager.dto.WriterStatus;
import com.torin.manager.jpa.entity.Writer;
import com.torin.manager.jpa.port.WriterPort;
import com.torin.manager.jpa.repository.WriterRepository;

import jakarta.persistence.EntityManager;

public class WriterAdapter implements WriterPort {
    private final WriterRepository writerRepository;
    private final EntityManager entityManager;

    public WriterAdapter(WriterRepository writerRepository, EntityManager entityManager) {
        this.writerRepository = writerRepository;
        this.entityManager = entityManager;
    }

    @Override
    public List<Writer> findAllByStatus(WriterStatus status) {
        return writerRepository.findAllByStatus(status);
    }

    @Override
    public List<Writer> findByStatusAndLastHeartbeatBefore(WriterStatus status, Instant deadline) {
        return writerRepository.findByStatusAndLastHeartbeatBefore(status, deadline);
    }

    @Override
    public Optional<Writer> findByWriterIdForUpdate(String writerId) {
        return writerRepository.findByWriterIdForUpdate(writerId);
    }

    @Override
    public void persist(Writer writer) {
        entityManager.persist(writer);
    }
}
