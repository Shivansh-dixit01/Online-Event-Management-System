package com.eventmanager.dao.jdbc;

import com.eventmanager.config.ConnectionProvider;
import com.eventmanager.dao.UserDao;
import com.eventmanager.model.AgeBand;
import com.eventmanager.model.Role;
import com.eventmanager.model.User;
import com.eventmanager.model.UserStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcUserDao extends AbstractJdbcDao implements UserDao {

    public JdbcUserDao(ConnectionProvider connectionProvider) {
        super(connectionProvider);
    }

    @Override
    public Optional<User> findById(long id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw translate("load user", ex);
        }
    }

    @Override
    public Optional<User> findByEmail(String email) {
        String sql = "SELECT * FROM users WHERE LOWER(email) = LOWER(?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw translate("lookup user by email", ex);
        }
    }

    @Override
    public List<User> findAll(String searchQuery, Role roleFilter, UserStatus statusFilter) {
        StringBuilder sql = new StringBuilder("SELECT * FROM users WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (searchQuery != null && !searchQuery.isBlank()) {
            sql.append(" AND (LOWER(full_name) LIKE ? OR LOWER(email) LIKE ?)");
            String like = "%" + searchQuery.trim().toLowerCase() + "%";
            params.add(like);
            params.add(like);
        }
        if (roleFilter != null) {
            sql.append(" AND role = ?");
            params.add(roleFilter.name());
        }
        if (statusFilter != null) {
            sql.append(" AND status = ?");
            params.add(statusFilter.name());
        }
        sql.append(" ORDER BY created_at DESC, id DESC");

        List<User> results = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(mapRow(rs));
                }
            }
            return results;
        } catch (SQLException ex) {
            throw translate("list users", ex);
        }
    }

    @Override
    public User create(User user) {
        String sql = """
                INSERT INTO users (full_name, email, password_hash, role, status, city, age_band, notifications_opt_in)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = getConnection();
             PreparedStatement ps = prepareInsert(conn, sql)) {
            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getPasswordHash());
            ps.setString(4, user.getRole().name());
            ps.setString(5, user.getStatus().name());
            setNullableString(ps, 6, user.getCity());
            ps.setString(7, user.getAgeBand().name());
            ps.setBoolean(8, user.isNotificationsOptIn());
            ps.executeUpdate();
            user.setId(extractGeneratedKey(ps));
            return user;
        } catch (SQLException ex) {
            throw translate("create user", ex);
        }
    }

    @Override
    public void update(User user) {
        String sql = """
                UPDATE users
                SET full_name = ?, email = ?, role = ?, status = ?, city = ?, age_band = ?, notifications_opt_in = ?
                WHERE id = ?
                """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getFullName());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getRole().name());
            ps.setString(4, user.getStatus().name());
            setNullableString(ps, 5, user.getCity());
            ps.setString(6, user.getAgeBand().name());
            ps.setBoolean(7, user.isNotificationsOptIn());
            ps.setLong(8, user.getId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw translate("update user", ex);
        }
    }

    @Override
    public void updateProfile(User user) {
        String sql = """
                UPDATE users
                SET full_name = ?, city = ?, age_band = ?, notifications_opt_in = ?
                WHERE id = ?
                """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getFullName());
            setNullableString(ps, 2, user.getCity());
            ps.setString(3, user.getAgeBand().name());
            ps.setBoolean(4, user.isNotificationsOptIn());
            ps.setLong(5, user.getId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw translate("update profile", ex);
        }
    }

    @Override
    public void updatePassword(long userId, String passwordHash) {
        String sql = "UPDATE users SET password_hash = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, passwordHash);
            ps.setLong(2, userId);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw translate("update password", ex);
        }
    }

    @Override
    public void updateStatus(long userId, UserStatus status) {
        String sql = "UPDATE users SET status = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setLong(2, userId);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw translate("update user status", ex);
        }
    }

    @Override
    public boolean hasDependentRecords(long userId) {
        String sql = """
                SELECT (
                    EXISTS(SELECT 1 FROM events WHERE organizer_id = ?) OR
                    EXISTS(SELECT 1 FROM registrations WHERE attendee_id = ?) OR
                    EXISTS(SELECT 1 FROM ticket_purchases WHERE attendee_id = ?)
                ) AS has_deps
                """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setLong(2, userId);
            ps.setLong(3, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getBoolean("has_deps");
            }
        } catch (SQLException ex) {
            throw translate("check user dependencies", ex);
        }
    }

    @Override
    public void deleteById(long userId) {
        String sql = "DELETE FROM users WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw translate("delete user", ex);
        }
    }

    @Override
    public int countAll() {
        return countQuery("SELECT COUNT(*) FROM users");
    }

    @Override
    public int countActive() {
        return countQuery("SELECT COUNT(*) FROM users WHERE status = 'ACTIVE'");
    }

    private int countQuery(String sql) {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException ex) {
            throw translate("count users", ex);
        }
    }

    private User mapRow(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getLong("id"));
        u.setFullName(rs.getString("full_name"));
        u.setEmail(rs.getString("email"));
        u.setPasswordHash(rs.getString("password_hash"));
        u.setRole(Role.valueOf(rs.getString("role")));
        u.setStatus(UserStatus.valueOf(rs.getString("status")));
        u.setCity(rs.getString("city"));
        String band = rs.getString("age_band");
        u.setAgeBand(band == null ? AgeBand.NOT_PROVIDED : AgeBand.valueOf(band));
        u.setNotificationsOptIn(rs.getBoolean("notifications_opt_in"));
        u.setCreatedAt(toLocalDateTime(rs.getTimestamp("created_at")));
        u.setUpdatedAt(toLocalDateTime(rs.getTimestamp("updated_at")));
        return u;
    }
}
