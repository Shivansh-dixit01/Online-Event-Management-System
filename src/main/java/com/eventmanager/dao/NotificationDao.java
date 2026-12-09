package com.eventmanager.dao;

import com.eventmanager.model.Notification;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface NotificationDao {
    Notification create(Notification notification);
    Notification create(Connection conn, Notification notification) throws SQLException;
    List<Notification> findByUserId(long userId, int limit);
    int countUnreadByUserId(long userId);
    void markAsRead(long notificationId, long userId);
    void markAllAsRead(long userId);
}
