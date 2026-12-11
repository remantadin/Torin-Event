package com.torin.manager.jpa.adapter;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import com.torin.manager.jpa.entity.WordGroupAll;
import com.torin.manager.jpa.port.WordGroupAllPort;

public class NoOpWordGroupAllAdapter implements WordGroupAllPort {

    @Override
    public Optional<WordGroupAll> findByIdGroup(Long idGroup) {
        return Optional.empty();
    }

    @Override
    public List<WordGroupAll> findByIdGroupIn(Collection<Long> ids) {
        return List.of();
    }

    @Override
    public List<WordGroupAll> findBatchByHandlerId(Long handlersId, Long lastId, Long limit) {
        return List.of();
    }

    @Override
    public Optional<WordGroupAll> findOneByHashGroupAndHandlersId(String hashGroup, Long handlersId) {
        return Optional.empty();
    }

    @Override
    public Optional<WordGroupAll> findOneByIdGroupAndHandlersId(Long idGroup, Long handlersId) {
        return Optional.empty();
    }

    @Override
    public void deleteById(Long id) {
    }

    @Override
    public Optional<WordGroupAll> findById(Long id) {
        return Optional.empty();
    }

    @Override
    public int updateLastHandle(Instant lastHandle, Long id) {
        return 0;
    }

    @Override
    public void persist(WordGroupAll wordGroupAll) {
    }
    
}
