package com.torin.manager.jpa.adapter;

import java.time.Instant;
import java.util.Optional;

import com.torin.manager.jpa.entity.TaskChat;
import com.torin.manager.jpa.port.TaskChatPort;

public class NoOpTaskChatAdapter implements TaskChatPort {

    @Override
    public void deleteByIdChat(Long idChat) {
    }

    @Override
    public Optional<TaskChat> findByIdChat(Long idChat) {
        return Optional.empty();
    }

    @Override
    public boolean existsByIdChat(Long idChat) {
        return false;
    }

    @Override
    public int updateLastParseUser(Long idChat, Instant date) {
        return 0;
    }

    @Override
    public void deleteById(Long id) {
    }

    @Override
    public Optional<TaskChat> findById(Long id) {
        return Optional.empty();
    }

    @Override
    public void persist(TaskChat taskChat) {
    }

}
