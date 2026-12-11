package com.torin.manager.jpa.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.torin.manager.jpa.entity.Session;

public interface SessionsRepository extends JpaRepository<Session, String> {

    @Query(value = """
            SELECT s.*
            FROM base_handler.sessions s
            WHERE NOT EXISTS (
                SELECT 1
                FROM base_handler.handlers h
                WHERE h.phone = s.phone
            )
            ORDER BY s.updated_at ASC
            """, nativeQuery = true)
    List<Session> findFreeSessions();
}
