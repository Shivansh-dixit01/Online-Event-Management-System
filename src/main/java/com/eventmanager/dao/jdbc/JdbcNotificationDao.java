package com.eventmanager.dao.jdbc;

import com.eventmanager.config.ConnectionProvider;
import com.eventmanager.dao.NotificationDao;
import com.eventmanager.model.Notification;
import com.eventmanager.model.NotificationCategory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class JdbcNotificationDao extends AbstractJdbcDao implements NotificationDao {

    public JdbcNotificationDao(ConnectionProvider connectionProvider) {
        super(connectionProvider);
    }

    @Override
    public Notification create(Notification notification) {
        try (Connection conn = getConnection()) {
            return create(conn, notification);
        } catch (SQLException ex) {
            throw translate("create notification", ex);
        }
    }

    @Override
    public Notification create(Connection conn, Notification n) throws SQLException {
        String sql = """
                INSERT INTO notifications (user_id, event_id, sender_id, category, title, message, is_read)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = prepareInsert(conn, sql)) {
            ps.setLong(1, n.getUserId());
            setNullableLong(ps, 2, n.getEventId());
            setNullableLong(ps, 3, n.getSenderId());
            ps.setString(4, n.getCategory().name());
            ps.setString(5, n.getTitle());
            ps.setString(6, n.getMessage());
            ps.setBoolean(7, n.isRead());
            ps.executeUpdate();
            n.setId(extractGeneratedKey(ps));
            return n;
        }
    }

    @Override
    public List<Notification> findByUserId(long userId, int limit) {
        String sql = """
                SELECT n.*, e.title AS event_title, s.full_name AS sender_name
                FROM notifications n
                LEFT JOIN events e ON e.id = n.event_id
                LEFT JOIN users s ON s.id = n.sender_id
                WHERE n.user_id = ?
                ORDER BY n.created_at DESC, n.id DESC
                LIMIT ?
                """;
        List<Notification> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Notification n = new Notification();
                    n.setId(rs.getLong("id"));
                    n.setUserId(rs.getLong("user_id"));
                    long evId = rs.getLong("event_id");
                    n.setEventId(rs.wasNull() ? null : evId);
                    long sndId = rs.getLong("sender_id");
                    n.setSenderId(rs.wasNull() ? null : sndId);
                    n.setCategory(NotificationCategory.valueOf(rs.getString("category")));
                    n.setTitle(rs.getString("title"));
                    n.setMessage(rs.getString("message"));
                    n.setRead(rs.getBoolean("is_read"));
                    n.setCreatedAt(toLocalDateTime(rs.getTimestamp("created_at")));
                    n.setEventTitle(rs.getString("event_title"));
                    n.setSenderName(rs.getString("sender_name"));
                    list.add(n);
                }
            }
            return list;
        } catch (SQLException ex) {
            throw translate("load notifications", ex);
        }
    }

    @Override
    public int countUnreadByUserId(long userId) {
        String sql = "SELECT COUNT(*) FROM notifications WHERE user_id = ? AND is_read = FALSE";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            throw translate("count unread notifications", ex);
        }
    }

    @Override
    public void markAsRead(long notificationId, long userId) {
        String sql = "UPDATE notifications SET is_read = TRUE WHERE id = ? AND user_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, notificationId);
            ps.setLong(2, userId);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw translate("mark notification read", ex);
        }
    }

    @Override
    public void markAllAsRead(long userId) {
        String sql = "UPDATE notifications SET is_read = TRUE WHERE user_id = ? AND is_read = FALSE";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw translate("mark all notifications read", ex);
        }
    }
}
