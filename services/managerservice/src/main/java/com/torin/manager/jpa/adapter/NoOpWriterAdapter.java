package com.torin.manager.jpa.adapter;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import com.torin.manager.dto.WriterStatus;
import com.torin.manager.jpa.entity.Writer;
import com.torin.manager.jpa.port.WriterPort;

public class NoOpWriterAdapter implements WriterPort{

    @Override
    public List<Writer> findByStatusAndLastHeartbeatBefore(WriterStatus status, Instant deadline) {
        return List.of();
    }

    @Override
    public Optional<Writer> findByWriterIdForUpdate(String writerId) {
        return Optional.empty();
    }

    @Override
    public List<Writer> findAllByStatus(WriterStatus status) {
        return List.of();
    }

    @Override
    public void persist(Writer writer) {
    }
    
}
