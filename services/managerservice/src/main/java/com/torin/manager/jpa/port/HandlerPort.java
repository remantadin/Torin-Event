package com.torin.manager.jpa.port;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import com.torin.manager.dto.HandlerCategory;
import com.torin.manager.jpa.entity.Handler;

public interface HandlerPort {

    Optional<Handler> findById(Long id);

    Optional<Handler> findByIdForUpdate(Long id);

    void deleteById(Long id);

    Handler getReference(Long handlerId);

    void persist(Handler handler);

    List<Handler> findAllWithRouting();

    List<Handler> findAllByCategory(HandlerCategory category);

    Optional<Long> findIdByMinCountGroup(HandlerCategory category);

    int updateCountGroupByIdIncrement(Long id);

    int updateCountGroupByIdDecrement(Long id);

    List<Long> updateStatesToRunning(Set<Long> handlerIds);

    List<Long> updateStatesToStopped(Set<Long> handlerIds);
}
