package com.torin.manager.jpa.entity;

import java.time.Instant;
import java.util.List;

import com.torin.manager.dto.WorkerStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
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
@Table(schema = "base_handler", name = "workers")
public class Worker {
    @Id
    @Column(name = "worker_id")
    private String workerId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private WorkerStatus status;

    @Column(name = "hostname")
    private String hostname;

    @Column(name = "capacity", nullable = false)
    private Integer capacity;

    @Column(name = "active_handlers", nullable = false)
    private Integer activeHandlers = 0;

    @Column(name = "last_heartbeat", nullable = false)
    private Instant lastHeartbeat = Instant.now();

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "worker")
    private List<HandlerRouting> routings;
}
