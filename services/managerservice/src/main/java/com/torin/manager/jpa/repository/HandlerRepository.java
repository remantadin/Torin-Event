package com.torin.manager.jpa.repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.torin.manager.dto.HandlerCategory;
import com.torin.manager.jpa.entity.Handler;

import jakarta.persistence.LockModeType;

public interface HandlerRepository extends JpaRepository<Handler, Long> {
    @Query("""
            SELECT h
            FROM Handler h
            LEFT JOIN FETCH h.handlerRouting
            ORDER BY h.id
            """)
    List<Handler> findAllWithRouting();

    @Modifying
    @Query(value = """
            UPDATE base_handler.handlers
            SET actual_state = :actualState,
                desired_state = :desiredState
            WHERE id IN (:handlerIds)
              AND actual_state IN :states
            RETURNING id
            """, nativeQuery = true)
    List<Long> updateActualStateAndDesiredState(@Param("desiredState") String desiredState,
            @Param("actualState") String actualState, @Param("handlerIds") Set<Long> handlerIds,
            @Param("states") List<String> states);

    List<Handler> findAllByCategory(HandlerCategory category);

    @Query("""
                SELECT h
            FROM Handler h
            WHERE h.id = :id
                """)
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Handler> findByIdForUpdate(@Param("id") Long id);

    @Query("""
            SELECT h.id
            FROM Handler h
            WHERE h.category = :category
            ORDER BY h.countGroup ASC
            """)
    Optional<Long> findFirstIdByCategoryOrderByCountGroupAsc(
            @Param("category") HandlerCategory category);

    @Modifying
    @Query("""
            UPDATE Handler h SET
            h.countGroup = h.countGroup + 1
            WHERE h.id = :id
                """)
    int updateCountGroupByIdIncrement(@Param("id") Long id);

    @Modifying
    @Query("""
            UPDATE Handler h SET
            h.countGroup = h.countGroup - 1
            WHERE h.id = :id
            AND h.countGroup > 0
                """)
    int updateCountGroupByIdDecrement(@Param("id") Long id);
}
