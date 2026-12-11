package com.torin.manager.jpa.entity;

import java.time.Instant;

import com.torin.manager.dto.HandlerActualState;
import com.torin.manager.dto.HandlerCategory;
import com.torin.manager.dto.HandlerDesiredState;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PreUpdate;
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
@Table(schema = "base_handler", name = "handlers")
public class Handler {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "api_id", nullable = false)
    private Long apiId;

    @Column(name = "hash", nullable = false)
    private String hash;

    @Column(name = "phone", nullable = false)
    private String phone;

    @Column(name = "directory_for_user_photo")
    private String directoryForUserPhoto;

    @Column(name = "directory_for_media")
    private String directoryForMedia;

    @Enumerated(EnumType.STRING)
    @Column(name = "category")
    private HandlerCategory category;

    @Column(name = "count_group")
    private Integer countGroup = 0;

    @Column(name = "name_handler")
    private String nameHandler;

    @Enumerated(EnumType.STRING)
    @Column(name = "desired_state", nullable = false)
    private HandlerDesiredState desiredState = HandlerDesiredState.STOPPED;

    @Enumerated(EnumType.STRING)
    @Column(name = "actual_state", nullable = false)
    private HandlerActualState actualState = HandlerActualState.STOPPED;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    @OneToOne(fetch = FetchType.LAZY, mappedBy = "handler")
    private HandlerRouting handlerRouting;

    @PreUpdate
    private void onUpdate() {
        updatedAt = Instant.now();
    }
}
