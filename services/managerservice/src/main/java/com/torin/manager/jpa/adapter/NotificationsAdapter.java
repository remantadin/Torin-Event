package com.torin.manager.jpa.adapter;

import java.util.Collection;
import java.util.List;

import com.torin.manager.jpa.entity.Notification;
import com.torin.manager.jpa.port.NotificationsPort;
import com.torin.manager.jpa.repository.NotificationsRepository;

import jakarta.persistence.EntityManager;

public class NotificationsAdapter implements NotificationsPort {

    private final NotificationsRepository notificationsRepository;
    private final EntityManager entityManager;

    public NotificationsAdapter(NotificationsRepository notificationsRepository, EntityManager entityManager) {
        this.notificationsRepository = notificationsRepository;
        this.entityManager = entityManager;
    }

    @Override
    public List<Notification> findByIsReadFalseOrderByUpdatedAtAsc() {
        return notificationsRepository.findByIsReadFalseOrderByUpdatedAtAsc();
    }

    @Override
    public int markAsRead(Collection<Long> ids) {
        return notificationsRepository.markAsRead(ids);
    }

    @Override
    public void persist(Notification notification) {
        entityManager.persist(notification);
    }
    
}
