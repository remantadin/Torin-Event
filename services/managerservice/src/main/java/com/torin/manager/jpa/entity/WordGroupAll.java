package com.torin.manager.jpa.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PostUpdate;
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
@Table(name = "word_group_all", schema = "base_group")
public class WordGroupAll {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_group")
    private Long idGroup;

    @Column(name = "info_group")
    private String infoGroup;

    @Column(name = "title_group")
    private String titleGroup;

    @Column(name = "find_group")
    private String findGroup;

    @Column(name = "hash_group")
    private String hashGroup;

    @Column(name = "id_user_join")
    private Long idUserJoin;

    @Column(name = "type")
    private Short type;

    @Column(name = "handlers_id")
    private Long handlersId;

    @Column(name = "last_handle")
    private Instant lastHandle;

    @Column(name = "total_send_request")
    private Integer totalSendRequest = 0;

    @Column(name = "total_detect_private")
    private Integer totalDetectPrivate = 0;

    @Column(name = "linked_id")
    private Long linkedId;

    @Column(name = "participants_count")
    private Long participantsCount;

    @Column(name = "created_date")
    private Instant createdDate;
    
    @Column(name = "flags")
    private String flags;

    @Column(name = "flags2")
    private String flags2;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @PostUpdate 
    private void onUpdate() {
        updatedAt = Instant.now();
    }
}
