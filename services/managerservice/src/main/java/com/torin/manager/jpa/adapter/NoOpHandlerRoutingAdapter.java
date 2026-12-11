package com.torin.manager.jpa.adapter;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import com.torin.manager.dto.HandlerActualState;
import com.torin.manager.jpa.entity.Handler;
import com.torin.manager.jpa.entity.HandlerRouting;
import com.torin.manager.jpa.port.HandlerRoutingPort;

public class NoOpHandlerRoutingAdapter implements HandlerRoutingPort {

    @Override
    public Optional<HandlerRouting> findByHandlerIdForUpdate(Long id) {
        return Optional.empty();
    }

    @Override
    public Optional<HandlerRouting> findByHandlerId(Long handlerId) {
        return Optional.empty();
    }

    @Override
    public List<HandlerRouting> findByWorkerId(String workerId) {
        return List.of();
    }

    @Override
    public void deleteById(Long handlerId) {
    }

    @Override
    public List<Handler> findHandlerByWorkerId(String workerId, Collection<HandlerActualState> excludedStates) {
        return List.of();
    }

    @Override
    public void persist(HandlerRouting handlerRouting) {
    }

    @Override
    public List<Long> findExistingHandlerIdByHandlerIdIn(Collection<Long> handlerIds, Collection<HandlerActualState> excludedStates) {
        return List.of();
    }
    
}
