package com.eventmanager.dao.jdbc;

import com.eventmanager.config.ConnectionProvider;
import com.eventmanager.dao.ActivityDao;
import com.eventmanager.model.SystemActivity;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class JdbcActivityDao extends AbstractJdbcDao implements ActivityDao {

    public JdbcActivityDao(ConnectionProvider connectionProvider) {
        super(connectionProvider);
    }

    @Override
    public void record(SystemActivity activity) {
        try (Connection conn = getConnection()) {
            record(conn, activity);
        } catch (SQLException ex) {
            throw translate("record system activity", ex);
        }
    }

    @Override
    public void record(Connection conn, SystemActivity a) throws SQLException {
        String sql = """
                INSERT INTO system_activities (actor_id, actor_name, actor_role, activity_type, entity_type, entity_id, summary)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = prepareInsert(conn, sql)) {
            setNullableLong(ps, 1, a.getActorId());
            ps.setString(2, a.getActorName());
            ps.setString(3, a.getActorRole());
            ps.setString(4, a.getActivityType());
            ps.setString(5, a.getEntityType());
            setNullableLong(ps, 6, a.getEntityId());
            ps.setString(7, a.getSummary());
            ps.executeUpdate();
            a.setId(extractGeneratedKey(ps));
        }
    }

    @Override
    public List<SystemActivity> findRecent(int limit) {
        String sql = "SELECT * FROM system_activities ORDER BY created_at DESC, id DESC LIMIT ?";
        List<SystemActivity> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    SystemActivity a = new SystemActivity();
                    a.setId(rs.getLong("id"));
                    long actor = rs.getLong("actor_id");
                    a.setActorId(rs.wasNull() ? null : actor);
                    a.setActorName(rs.getString("actor_name"));
                    a.setActorRole(rs.getString("actor_role"));
                    a.setActivityType(rs.getString("activity_type"));
                    a.setEntityType(rs.getString("entity_type"));
                    long ent = rs.getLong("entity_id");
                    a.setEntityId(rs.wasNull() ? null : ent);
                    a.setSummary(rs.getString("summary"));
                    a.setCreatedAt(toLocalDateTime(rs.getTimestamp("created_at")));
                    list.add(a);
                }
            }
            return list;
        } catch (SQLException ex) {
            throw translate("load system activities", ex);
        }
    }
}
