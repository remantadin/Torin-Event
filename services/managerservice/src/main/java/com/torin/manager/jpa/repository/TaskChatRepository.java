package com.torin.manager.jpa.repository;

import java.time.Instant;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.torin.manager.jpa.entity.TaskChat;

public interface TaskChatRepository extends JpaRepository<TaskChat, Long> {
    void deleteByIdChat(Long idChat);

    Optional<TaskChat> findByIdChat(Long idChat);

    boolean existsByIdChat(Long idChat);

    @Modifying
    @Query("""
            UPDATE TaskChat tc
            SET tc.dateParseUser = :date
            WHERE tc.idChat = :idChat
            """)
    int updateLastParseUser(@Param("idChat") Long idChat, @Param("date") Instant date);
}
