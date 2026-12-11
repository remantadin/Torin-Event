package com.torin.manager.jpa.adapter;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import com.torin.manager.jpa.entity.WordGroupAll;
import com.torin.manager.jpa.port.WordGroupAllPort;
import com.torin.manager.jpa.repository.WordGroupAllRepository;

import jakarta.persistence.EntityManager;

public class WordGroupAllAdapter implements WordGroupAllPort {

    private final WordGroupAllRepository wordGroupAllRepository;

    private final EntityManager entityManager;

    public WordGroupAllAdapter(WordGroupAllRepository wordGroupAllRepository, EntityManager entityManager) {
        this.wordGroupAllRepository = wordGroupAllRepository;
        this.entityManager = entityManager;
    }

    @Override
    public Optional<WordGroupAll> findByIdGroup(Long idGroup) {
        return wordGroupAllRepository.findByIdGroup(idGroup);
    }

    @Override
    public List<WordGroupAll> findByIdGroupIn(Collection<Long> ids) {
        return wordGroupAllRepository.findByIdGroupIn(ids);
    }

    @Override
    public List<WordGroupAll> findBatchByHandlerId(Long handlersId, Long lastId, Long limit) {
        return wordGroupAllRepository.findBatchByHandlerId(handlersId, lastId, limit);
    }

    @Override
    public Optional<WordGroupAll> findOneByHashGroupAndHandlersId(String hashGroup, Long handlersId) {
        return wordGroupAllRepository.findOneByHashGroupAndHandlersId(hashGroup, handlersId);
    }

    @Override
    public Optional<WordGroupAll> findOneByIdGroupAndHandlersId(Long idGroup, Long handlersId) {
        return wordGroupAllRepository.findOneByIdGroupAndHandlersId(idGroup, handlersId);
    }

    @Override
    public void deleteById(Long id) {
        wordGroupAllRepository.deleteById(id);
    }

    @Override
    public Optional<WordGroupAll> findById(Long id) {
        return wordGroupAllRepository.findById(id);
    }

    @Override
    public int updateLastHandle(Instant lastHandle, Long id) {
        return wordGroupAllRepository.updateLastHandle(lastHandle, id);
    }

    @Override
    public void persist(WordGroupAll wordGroupAll) {
        entityManager.persist(wordGroupAll);
    }
}
