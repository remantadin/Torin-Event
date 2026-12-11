package com.torin.manager.jpa.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.torin.manager.jpa.entity.Notification;

public interface NotificationsRepository extends JpaRepository<Notification, Long> {
    public List<Notification> findByIsReadFalseOrderByUpdatedAtAsc();

    @Modifying
    @Query("""
            UPDATE Notification n
            SET n.isRead = true,
                n.updatedAt = CURRENT_TIMESTAMP
            WHERE n.id IN :ids
            """)
    int markAsRead(@Param("ids") Collection<Long> ids);
}
