package com.torin.manager.jpa.port;

import java.time.Instant;
import java.util.Optional;

import com.torin.manager.jpa.entity.TaskChat;

public interface TaskChatPort {
    void deleteByIdChat(Long idChat);

    void deleteById(Long id);

    void persist(TaskChat taskChat);

    Optional<TaskChat> findByIdChat(Long idChat);

    Optional<TaskChat> findById(Long id);

    boolean existsByIdChat(Long idChat);

    int updateLastParseUser(Long idChat, Instant date);

}
