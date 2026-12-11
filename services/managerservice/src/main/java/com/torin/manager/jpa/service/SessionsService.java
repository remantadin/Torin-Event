package com.torin.manager.jpa.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.torin.manager.dto.SessionDTO;
import com.torin.manager.jpa.port.SessionsPort;
import com.torin.manager.service.MapperService;

@Service 
public class SessionsService {
    private final SessionsPort sessionsPort;
    private final MapperService mapperService;

    public SessionsService(SessionsPort sessionsPort, MapperService mapperService) {
        this.sessionsPort = sessionsPort;
        this.mapperService = mapperService;
    }

    @Transactional(readOnly = true)
    public List<SessionDTO> findFreeSession() {
        return sessionsPort.findFreeSessions().stream().map(mapperService::toDto).toList();
    }
}
