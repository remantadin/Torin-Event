package com.torin.manager.jpa.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.torin.manager.dto.HandlerActualState;
import com.torin.manager.jpa.entity.Handler;
import com.torin.manager.jpa.entity.HandlerRouting;

import jakarta.persistence.LockModeType;

public interface HandlerRoutingRepository extends JpaRepository<HandlerRouting, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT hr FROM HandlerRouting hr WHERE hr.handlerId = :id
            """)
    Optional<HandlerRouting> findByHandlerIdForUpdate(@Param("id") Long handlerId);

    List<HandlerRouting> findByWorker_WorkerId(String workerId);

    @Query("""
        SELECT hr.handler 
        FROM HandlerRouting hr
        WHERE hr.worker.id = :workerId
        AND hr.handler.actualState NOT IN :excludedStates
        """)
    List<Handler> findHandlerByWorker_WorkerId(@Param("workerId") String workerId, @Param("excludedStates") Collection<HandlerActualState> excludedStates);
    
    @Query("""
                SELECT hr.handlerId FROM
                HandlerRouting hr
                WHERE hr.handlerId IN :handlerIds
                AND hr.handler.actualState NOT IN :excludedStates
            """)
    List<Long> findExistingHandlerIdByHandlerIdIn(@Param("handlerIds") Collection<Long> handlerIds, @Param("excludedStates") Collection<HandlerActualState> excludedStates);
}
