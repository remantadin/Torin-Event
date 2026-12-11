package com.torin.manager.jpa.adapter;

import java.util.List;

import com.torin.manager.jpa.entity.Session;
import com.torin.manager.jpa.port.SessionsPort;
import com.torin.manager.jpa.repository.SessionsRepository;

public class SessionsAdapter implements SessionsPort {
    private final SessionsRepository sessionsRepository;

    public SessionsAdapter(SessionsRepository sessionsRepository) {
        this.sessionsRepository = sessionsRepository;
    }
    @Override
    public List<Session> findFreeSessions() {
        return sessionsRepository.findFreeSessions();
    }
    
}
