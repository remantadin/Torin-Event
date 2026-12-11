package com.torin.manager.jpa.repository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.torin.manager.jpa.entity.WordGroupAll;

public interface WordGroupAllRepository extends JpaRepository<WordGroupAll, Long> {

    Optional<WordGroupAll> findByIdGroup(Long idGroup);

    List<WordGroupAll> findByIdGroupIn(Collection<Long> ids);

    @Query(value = """
            SELECT *
            FROM base_group.word_group_all
            WHERE handlers_id = :handlersId
            AND id > :lastId
            ORDER BY id ASC
            LIMIT :limit
            """, nativeQuery = true)
    List<WordGroupAll> findBatchByHandlerId(@Param("handlersId") Long handlersId, @Param("lastId") Long lastId, @Param("limit") Long limit);

    Optional<WordGroupAll> findOneByHashGroupAndHandlersId(String hashGroup, Long handlersId);

    Optional<WordGroupAll> findOneByIdGroupAndHandlersId(Long idGroup, Long handlersId);

    void deleteById(Long id);

    Optional<WordGroupAll> findById(Long id);

    @Modifying
    @Query("""
                UPDATE WordGroupAll wg
                SET wg.handlersId = :handlersId,
                    wg.totalSendRequest = :totalSendRequest,
                    wg.totalDetectPrivate = :totalDetectPrivate
                WHERE wg.id = :id
            """)
    int updateHandlersIdAndTotalSRAndTotalDP(@Param("handlersId") Long handlersId, @Param("id") Long id,
            @Param("totalSendRequest") Integer totalSendRequest,
            @Param("totalDetectPrivate") Integer totalDetectPrivate);

    @Modifying
    @Query("""
                UPDATE WordGroupAll wg
                SET wg.lastHandle = :lastHandle
                WHERE wg.id = :id
            """)
    int updateLastHandle(@Param("lastHandle") Instant lastHandle, @Param("id") Long id);
}
