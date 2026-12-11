package com.torin.manager.jpa.port;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import com.torin.manager.dto.HandlerActualState;
import com.torin.manager.jpa.entity.Handler;
import com.torin.manager.jpa.entity.HandlerRouting;

public interface HandlerRoutingPort {
    Optional<HandlerRouting> findByHandlerIdForUpdate(Long id);

    List<Handler> findHandlerByWorkerId(String workerId, Collection<HandlerActualState> excludedStates);

    Optional<HandlerRouting> findByHandlerId(Long handlerId);
    
    List<HandlerRouting> findByWorkerId(String workerId);

    List<Long> findExistingHandlerIdByHandlerIdIn(Collection<Long> handlerIds, Collection<HandlerActualState> excludedStates);

    void deleteById(Long handlerId);

    void persist(HandlerRouting handlerRouting);
}
