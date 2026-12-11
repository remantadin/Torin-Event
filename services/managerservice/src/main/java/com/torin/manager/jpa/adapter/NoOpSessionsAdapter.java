package com.torin.manager.jpa.adapter;

import java.util.List;

import com.torin.manager.jpa.entity.Session;
import com.torin.manager.jpa.port.SessionsPort;

public class NoOpSessionsAdapter implements SessionsPort {

    @Override
    public List<Session> findFreeSessions() {
        return List.of();
    }
    
}
