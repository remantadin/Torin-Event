package com.torin.manager.jpa.adapter;

import java.time.Instant;
import java.util.Optional;

import com.torin.manager.jpa.entity.TaskChat;
import com.torin.manager.jpa.port.TaskChatPort;
import com.torin.manager.jpa.repository.TaskChatRepository;

import jakarta.persistence.EntityManager;

public class TaskChatAdapter implements TaskChatPort {

    private final TaskChatRepository taskChatRepository;
    private final EntityManager entityManager;

    public TaskChatAdapter(TaskChatRepository taskChatRepository, EntityManager entityManager) {
        this.taskChatRepository = taskChatRepository;
        this.entityManager = entityManager;
    }

    @Override
    public void deleteByIdChat(Long idChat) {
        taskChatRepository.deleteByIdChat(idChat);
    }

    @Override
    public Optional<TaskChat> findByIdChat(Long idChat) {
        return taskChatRepository.findByIdChat(idChat);
    }

    @Override
    public boolean existsByIdChat(Long idChat) {
        return taskChatRepository.existsByIdChat(idChat);
    }

    @Override
    public int updateLastParseUser(Long idChat, Instant date) {
        return taskChatRepository.updateLastParseUser(idChat, date);
    }

    @Override
    public void deleteById(Long id) {
        taskChatRepository.deleteById(id);
    }

    @Override
    public Optional<TaskChat> findById(Long id) {
        return taskChatRepository.findById(id);
    }

    @Override
    public void persist(TaskChat taskChat) {
        entityManager.persist(taskChat);
    }
}
