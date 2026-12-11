package com.torin.manager.jpa.adapter;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import com.torin.manager.dto.HandlerActualState;
import com.torin.manager.jpa.entity.Handler;
import com.torin.manager.jpa.entity.HandlerRouting;
import com.torin.manager.jpa.port.HandlerRoutingPort;
import com.torin.manager.jpa.repository.HandlerRoutingRepository;

import jakarta.persistence.EntityManager;

public class HandlerRoutingAdapter implements HandlerRoutingPort {
    private final HandlerRoutingRepository handlerRoutingRepository;
    private final EntityManager entityManager;

    public HandlerRoutingAdapter(HandlerRoutingRepository handlerRoutingRepository, EntityManager entityManager) {
        this.handlerRoutingRepository = handlerRoutingRepository;
        this.entityManager = entityManager;
    }
    
    @Override
    public Optional<HandlerRouting> findByHandlerIdForUpdate(Long id) {
        return handlerRoutingRepository.findByHandlerIdForUpdate(id);
    }

    @Override
    public Optional<HandlerRouting> findByHandlerId(Long handlerId) {
        return handlerRoutingRepository.findById(handlerId);
    }

    @Override
    public List<HandlerRouting> findByWorkerId(String workerId) {
        return handlerRoutingRepository.findByWorker_WorkerId(workerId);
    }

    @Override
    public void deleteById(Long handlerId) {
        handlerRoutingRepository.deleteById(handlerId);
    }

    @Override
    public List<Handler> findHandlerByWorkerId(String workerId, Collection<HandlerActualState> excludedStates) {
        return handlerRoutingRepository.findHandlerByWorker_WorkerId(workerId, excludedStates);
    }

    @Override
    public void persist(HandlerRouting handlerRouting) {
        entityManager.persist(handlerRouting);
    }

    @Override
    public List<Long> findExistingHandlerIdByHandlerIdIn(Collection<Long> handlerIds, Collection<HandlerActualState> excludedStates) {
        return handlerRoutingRepository.findExistingHandlerIdByHandlerIdIn(handlerIds, excludedStates);
    }
    
}
