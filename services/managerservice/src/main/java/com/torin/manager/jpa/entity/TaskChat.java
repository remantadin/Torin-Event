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
@Table(name = "task_chats", schema = "base_handler")
public class TaskChat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "id_chat", nullable = false)
    private Long idChat;

    @Column(name = "offset_id_new_message")
    private Long offsetIdNewMessage;

    @Column(name = "offset_id_old_message")
    private Long offsetIdOldMessage;

    @Column(name = "date_parse_user")
    private Instant dateParseUser;
    
    @Column(name = "date_of_last_record")
    public Instant dateOfLastRecord;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    @PostUpdate 
    private void onUpdate() {
        updatedAt = Instant.now();
    }
}
