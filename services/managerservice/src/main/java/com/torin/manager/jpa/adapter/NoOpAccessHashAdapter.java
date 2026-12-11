package com.torin.manager.jpa.adapter;

import java.util.Optional;

import com.torin.manager.dto.AccessHashDto;
import com.torin.manager.jpa.port.AccessHashPort;

public class NoOpAccessHashAdapter implements AccessHashPort {

    @Override
    public int insertDoUpdate(Long idUser, Long idGroup, Long hash) {
        return 0;
    }

    @Override
    public int deleteByIdUserAndIdGroup(Long idUser, Long idGroup) {
        return 0;
    }

    @Override
    public Optional<AccessHashDto> findByIdUserAndIdGroup(Long idUser, Long idGroup) {
        return Optional.empty();
    }
    
}
