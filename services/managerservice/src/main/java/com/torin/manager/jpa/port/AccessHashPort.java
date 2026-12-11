package com.torin.manager.jpa.port;

import java.util.Optional;

import com.torin.manager.dto.AccessHashDto;

public interface AccessHashPort {
    int insertDoUpdate(Long idUser, Long idGroup, Long hash);

    int deleteByIdUserAndIdGroup(Long idUser, Long idGroup);

    Optional<AccessHashDto> findByIdUserAndIdGroup(Long idUser, Long idGroup);
}
