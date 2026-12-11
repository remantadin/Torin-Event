package com.torin.manager.jpa.adapter;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.torin.manager.dto.HandlerCategory;
import com.torin.manager.jpa.entity.Handler;
import com.torin.manager.jpa.port.HandlerPort;

public class NoOpHandlerAdapter implements HandlerPort {

    @Override
    public Optional<Long> findIdByMinCountGroup(HandlerCategory category) {
        return Optional.empty();
    }

    @Override
    public int updateCountGroupByIdIncrement(Long id) {
        return 0;
    }

    @Override
    public int updateCountGroupByIdDecrement(Long id) {
        return 0;
    }

    @Override
    public Optional<Handler> findById(Long id) {
        return Optional.empty();
    }

    @Override
    public void deleteById(Long id) {
    }

    @Override
    public Optional<Handler> findByIdForUpdate(Long id) {
        return Optional.empty();
    }

    @Override
    public List<Handler> findAllWithRouting() {
        return List.of();
    }

    @Override
    public List<Handler> findAllByCategory(HandlerCategory category) {
        return List.of();
    }

    @Override
    public List<Long> updateStatesToRunning(Set<Long> handlerIds) {
        return List.of();
    }

    @Override
    public void persist(Handler handler) {
    }

    @Override
    public Handler getReference(Long handlerId) {
        return null;
    }

    @Override
    public List<Long> updateStatesToStopped(Set<Long> handlerIds) {
        return List.of();
    }

}
