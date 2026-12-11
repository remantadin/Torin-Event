package com.torin.manager.jpa.port;

import java.util.List;

import com.torin.manager.jpa.entity.Session;

public interface SessionsPort {
    List<Session> findFreeSessions();
}
