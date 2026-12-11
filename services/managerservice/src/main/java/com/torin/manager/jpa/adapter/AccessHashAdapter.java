package com.torin.manager.jpa.adapter;

import java.util.Optional;

import com.torin.manager.dto.AccessHashDto;
import com.torin.manager.jpa.port.AccessHashPort;
import com.torin.manager.jpa.repository.AccessHashRepository;


public class AccessHashAdapter implements AccessHashPort {

    private final AccessHashRepository accessHashRepository;

    public AccessHashAdapter(AccessHashRepository accessHashRepository) {
        this.accessHashRepository = accessHashRepository;
    }
    
    @Override
    public int insertDoUpdate(Long idUser, Long idGroup, Long hash) {
        return accessHashRepository.insertDoUpdate(idUser, idGroup, hash);
    }

    @Override
    public int deleteByIdUserAndIdGroup(Long idUser, Long idGroup) {
        return accessHashRepository.deleteByIdUserAndIdGroup(idUser, idGroup);
    }

    @Override
    public Optional<AccessHashDto> findByIdUserAndIdGroup(Long idUser, Long idGroup) {
        return accessHashRepository.findByIdUserAndIdGroup(idUser, idGroup);
    }
    
}
