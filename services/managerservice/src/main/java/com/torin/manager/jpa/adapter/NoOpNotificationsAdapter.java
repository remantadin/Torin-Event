package com.torin.manager.jpa.adapter;

import java.util.Collection;
import java.util.List;

import com.torin.manager.jpa.entity.Notification;
import com.torin.manager.jpa.port.NotificationsPort;

public class NoOpNotificationsAdapter implements NotificationsPort {

    @Override
    public List<Notification> findByIsReadFalseOrderByUpdatedAtAsc() {
        return List.of();
    }

    @Override
    public int markAsRead(Collection<Long> ids) {
        return 0;
    }

    @Override
    public void persist(Notification notification) {
    }
    
}
