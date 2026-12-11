package com.torin.manager.jpa.entity;

import java.time.Instant;

import com.torin.manager.dto.WriterStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter 
@NoArgsConstructor
@AllArgsConstructor
@Table(schema = "base_handler", name = "writers")
public class Writer {
    @Id
    @Column(name = "writer_id")
    private String writerId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private WriterStatus status;

    @Column(name = "last_heartbeat", nullable = false)
    private Instant lastHeartbeat = Instant.now();

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();
}
