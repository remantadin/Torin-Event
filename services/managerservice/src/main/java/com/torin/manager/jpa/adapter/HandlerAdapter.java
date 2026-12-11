package com.torin.manager.jpa.adapter;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.torin.manager.dto.HandlerActualState;
import com.torin.manager.dto.HandlerCategory;
import com.torin.manager.dto.HandlerDesiredState;
import com.torin.manager.jpa.entity.Handler;
import com.torin.manager.jpa.port.HandlerPort;
import com.torin.manager.jpa.repository.HandlerRepository;

import jakarta.persistence.EntityManager;

public class HandlerAdapter implements HandlerPort {

    private final HandlerRepository handlerRepository;
    private final EntityManager entityManager;

    public HandlerAdapter(HandlerRepository handlerRepository, EntityManager entityManager) {
        this.handlerRepository = handlerRepository;
        this.entityManager = entityManager;
    }

    @Override
    public Optional<Long> findIdByMinCountGroup(HandlerCategory category) {
        return handlerRepository.findFirstIdByCategoryOrderByCountGroupAsc(category);
    }

    @Override
    public int updateCountGroupByIdIncrement(Long id) {
        return handlerRepository.updateCountGroupByIdIncrement(id);
    }

    @Override
    public int updateCountGroupByIdDecrement(Long id) {
        return handlerRepository.updateCountGroupByIdDecrement(id);
    }

    @Override
    public Optional<Handler> findById(Long id) {
        return handlerRepository.findById(id);
    }

    @Override
    public void deleteById(Long id) {
        handlerRepository.deleteById(id);
    }

    @Override
    public Optional<Handler> findByIdForUpdate(Long id) {
        return handlerRepository.findByIdForUpdate(id);
    }

    @Override
    public List<Handler> findAllWithRouting() {
        return handlerRepository.findAllWithRouting();
    }

    @Override
    public List<Handler> findAllByCategory(HandlerCategory category) {
        return handlerRepository.findAllByCategory(category);
    }

    @Override
    public List<Long> updateStatesToRunning(Set<Long> handlerIds) {
        return handlerRepository.updateActualStateAndDesiredState(HandlerDesiredState.RUNNING.name(),
                HandlerActualState.RUNNING.name(), handlerIds,
                List.of(HandlerActualState.LOST.name(), HandlerActualState.STOPPED.name()));
    }

    @Override
    public List<Long> updateStatesToStopped(Set<Long> handlerIds) {
        return handlerRepository.updateActualStateAndDesiredState(HandlerDesiredState.STOPPED.name(),
                HandlerActualState.STOPPED.name(), handlerIds,
                List.of(HandlerActualState.LOST.name(), HandlerActualState.RUNNING.name()));
    }

    @Override
    public void persist(Handler handler) {
        entityManager.persist(handler);
    }

    @Override
    public Handler getReference(Long handlerId) {
        return entityManager.getReference(Handler.class, handlerId);
    }
}
