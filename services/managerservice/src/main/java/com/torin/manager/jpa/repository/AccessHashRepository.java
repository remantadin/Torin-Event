package com.torin.manager.jpa.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.torin.manager.dto.AccessHashDto;
import com.torin.manager.jpa.entity.AccessHash;

public interface AccessHashRepository extends JpaRepository<AccessHash, Long> {

        @Modifying
        @Query(value = """
                        INSERT INTO base_handler.access_hashes (id_user, id_group, hash)
                        VALUES (:idUser, :idGroup, :hash) ON CONFLICT (id_user, id_group)
                        DO UPDATE SET hash = EXCLUDED.hash, updated_at = now()
                        """, nativeQuery = true)
        int insertDoUpdate(@Param("idUser") Long idUser, @Param("idGroup") Long idGroup, @Param("hash") Long hash);

        @Modifying
        @Query(value = """
                        DELETE FROM AccessHash ah
                        WHERE ah.idUser = :idUser AND ah.idGroup = :idGroup
                        """)
        int deleteByIdUserAndIdGroup(@Param("idUser") Long idUser, @Param("idGroup") Long idGroup);

        @Query(value = """
                        SELECT ah FROM AccessHash ah
                        WHERE ah.idUser = :idUser AND ah.idGroup = :idGroup
                        """)
        Optional<AccessHashDto> findByIdUserAndIdGroup(@Param("idUser") Long idUser, @Param("idGroup") Long idGroup);
}
