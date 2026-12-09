package com.eventmanager.dao.jdbc;

import com.eventmanager.config.ConnectionProvider;
import com.eventmanager.dao.TicketTypeDao;
import com.eventmanager.model.TicketType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcTicketTypeDao extends AbstractJdbcDao implements TicketTypeDao {

    public JdbcTicketTypeDao(ConnectionProvider connectionProvider) {
        super(connectionProvider);
    }

    @Override
    public Optional<TicketType> findById(long id) {
        String sql = "SELECT * FROM ticket_types WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw translate("load ticket type", ex);
        }
    }

    @Override
    public Optional<TicketType> findByIdForUpdate(Connection conn, long id) throws SQLException {
        String sql = "SELECT * FROM ticket_types WHERE id = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public List<TicketType> findByEventId(long eventId) {
        String sql = "SELECT * FROM ticket_types WHERE event_id = ? ORDER BY price ASC, id ASC";
        List<TicketType> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException ex) {
            throw translate("list ticket types", ex);
        }
    }

    @Override
    public TicketType create(TicketType t) {
        String sql = """
                INSERT INTO ticket_types (event_id, name, description, price, total_quantity, available_quantity, max_per_order, sales_end_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = getConnection();
             PreparedStatement ps = prepareInsert(conn, sql)) {
            ps.setLong(1, t.getEventId());
            ps.setString(2, t.getName());
            setNullableString(ps, 3, t.getDescription());
            ps.setBigDecimal(4, t.getPrice());
            ps.setInt(5, t.getTotalQuantity());
            ps.setInt(6, t.getAvailableQuantity());
            ps.setInt(7, t.getMaxPerOrder());
            ps.setTimestamp(8, toTimestamp(t.getSalesEndAt()));
            ps.executeUpdate();
            t.setId(extractGeneratedKey(ps));
            return t;
        } catch (SQLException ex) {
            throw translate("create ticket type", ex);
        }
    }

    @Override
    public void update(TicketType t) {
        String sql = """
                UPDATE ticket_types
                SET name = ?, description = ?, price = ?, total_quantity = ?, available_quantity = ?, max_per_order = ?, sales_end_at = ?
                WHERE id = ? AND event_id = ?
                """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, t.getName());
            setNullableString(ps, 2, t.getDescription());
            ps.setBigDecimal(3, t.getPrice());
            ps.setInt(4, t.getTotalQuantity());
            ps.setInt(5, t.getAvailableQuantity());
            ps.setInt(6, t.getMaxPerOrder());
            ps.setTimestamp(7, toTimestamp(t.getSalesEndAt()));
            ps.setLong(8, t.getId());
            ps.setLong(9, t.getEventId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw translate("update ticket type", ex);
        }
    }

    @Override
    public void updateAvailableQuantity(Connection conn, long ticketTypeId, int newAvailableQuantity) throws SQLException {
        String sql = "UPDATE ticket_types SET available_quantity = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, newAvailableQuantity);
            ps.setLong(2, ticketTypeId);
            ps.executeUpdate();
        }
    }

    @Override
    public boolean deleteIfUnused(long ticketTypeId, long eventId) {
        String checkSql = "SELECT COUNT(*) FROM ticket_purchases WHERE ticket_type_id = ?";
        String deleteSql = "DELETE FROM ticket_types WHERE id = ? AND event_id = ?";
        try (Connection conn = getConnection()) {
            try (PreparedStatement check = conn.prepareStatement(checkSql)) {
                check.setLong(1, ticketTypeId);
                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        return false;
                    }
                }
            }
            try (PreparedStatement del = conn.prepareStatement(deleteSql)) {
                del.setLong(1, ticketTypeId);
                del.setLong(2, eventId);
                return del.executeUpdate() > 0;
            }
        } catch (SQLException ex) {
            throw translate("delete ticket type", ex);
        }
    }

    private TicketType mapRow(ResultSet rs) throws SQLException {
        TicketType t = new TicketType();
        t.setId(rs.getLong("id"));
        t.setEventId(rs.getLong("event_id"));
        t.setName(rs.getString("name"));
        t.setDescription(rs.getString("description"));
        t.setPrice(rs.getBigDecimal("price"));
        t.setTotalQuantity(rs.getInt("total_quantity"));
        t.setAvailableQuantity(rs.getInt("available_quantity"));
        t.setMaxPerOrder(rs.getInt("max_per_order"));
        t.setSalesEndAt(toLocalDateTime(rs.getTimestamp("sales_end_at")));
        t.setCreatedAt(toLocalDateTime(rs.getTimestamp("created_at")));
        t.setUpdatedAt(toLocalDateTime(rs.getTimestamp("updated_at")));
        return t;
    }
}
