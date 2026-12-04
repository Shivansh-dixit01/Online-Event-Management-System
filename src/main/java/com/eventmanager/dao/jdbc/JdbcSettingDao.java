package com.eventmanager.dao.jdbc;

import com.eventmanager.config.ConnectionProvider;
import com.eventmanager.dao.SettingDao;
import com.eventmanager.model.SystemSetting;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcSettingDao extends AbstractJdbcDao implements SettingDao {

    public JdbcSettingDao(ConnectionProvider connectionProvider) {
        super(connectionProvider);
    }

    @Override
    public List<SystemSetting> findAll() {
        String sql = "SELECT * FROM system_settings ORDER BY setting_key ASC";
        List<SystemSetting> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
            return list;
        } catch (SQLException ex) {
            throw translate("load system settings", ex);
        }
    }

    @Override
    public Optional<SystemSetting> findByKey(String key) {
        String sql = "SELECT * FROM system_settings WHERE setting_key = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, key);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw translate("load setting", ex);
        }
    }

    @Override
    public void upsert(SystemSetting setting) {
        String sql = """
                INSERT INTO system_settings (setting_key, setting_value, description, updated_by)
                VALUES (?, ?, ?, ?)
                ON DUPLICATE KEY UPDATE
                    setting_value = VALUES(setting_value),
                    description = COALESCE(VALUES(description), description),
                    updated_by = VALUES(updated_by)
                """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, setting.getKey());
            ps.setString(2, setting.getValue());
            ps.setString(3, setting.getDescription());
            setNullableLong(ps, 4, setting.getUpdatedBy());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw translate("save system setting", ex);
        }
    }

    private SystemSetting mapRow(ResultSet rs) throws SQLException {
        SystemSetting s = new SystemSetting();
        s.setKey(rs.getString("setting_key"));
        s.setValue(rs.getString("setting_value"));
        s.setDescription(rs.getString("description"));
        long upd = rs.getLong("updated_by");
        s.setUpdatedBy(rs.wasNull() ? null : upd);
        s.setUpdatedAt(toLocalDateTime(rs.getTimestamp("updated_at")));
        return s;
    }
}
