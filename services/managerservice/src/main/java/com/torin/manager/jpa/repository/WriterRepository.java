package com.torin.manager.jpa.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.torin.manager.dto.WriterStatus;
import com.torin.manager.jpa.entity.Writer;

import jakarta.persistence.LockModeType;

public interface WriterRepository extends JpaRepository<Writer, String> {

    List<Writer> findAllByStatus(WriterStatus status);

    List<Writer> findByStatusAndLastHeartbeatBefore(WriterStatus status, Instant deadline);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT w FROM Writer w WHERE w.writerId = :id
            """)
    Optional<Writer> findByWriterIdForUpdate(@Param("id") String writerId);
}
