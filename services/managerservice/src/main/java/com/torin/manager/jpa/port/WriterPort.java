package com.torin.manager.jpa.port;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import com.torin.manager.dto.WriterStatus;
import com.torin.manager.jpa.entity.Writer;

public interface WriterPort {
    List<Writer> findAllByStatus(WriterStatus status);

    List<Writer> findByStatusAndLastHeartbeatBefore(WriterStatus status, Instant deadline);

    Optional<Writer> findByWriterIdForUpdate(String writerId);

    void persist(Writer writer);
}
