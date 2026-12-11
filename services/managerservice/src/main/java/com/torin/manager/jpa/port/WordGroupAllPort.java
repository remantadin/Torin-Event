
package com.torin.manager.jpa.port;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import com.torin.manager.jpa.entity.WordGroupAll;

public interface WordGroupAllPort {
        Optional<WordGroupAll> findByIdGroup(Long idGroup);

        List<WordGroupAll> findByIdGroupIn(Collection<Long> ids);

        List<WordGroupAll> findBatchByHandlerId(Long handlersId, Long lastId, Long limit);

        Optional<WordGroupAll> findOneByHashGroupAndHandlersId(String hashGroup, Long handlersId);

        Optional<WordGroupAll> findOneByIdGroupAndHandlersId(Long idGroup, Long handlersId);

        void deleteById(Long id);

        void persist(WordGroupAll wordGroupAll);

        Optional<WordGroupAll> findById(Long id);

        int updateLastHandle(Instant lastHandle, Long id);
}