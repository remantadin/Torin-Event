package com.torin.manager.jpa.port;

import java.util.Collection;
import java.util.List;

import com.torin.manager.jpa.entity.Notification;

public interface NotificationsPort {
    List<Notification> findByIsReadFalseOrderByUpdatedAtAsc();

    int markAsRead(Collection<Long> ids);

    void persist(Notification notification);
}
