package com.eventmanager.dao.jdbc;

import com.eventmanager.config.ConnectionProvider;
import com.eventmanager.dao.WaitlistDao;
import com.eventmanager.model.WaitlistEntry;
import com.eventmanager.model.WaitlistStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcWaitlistDao extends AbstractJdbcDao implements WaitlistDao {

    public JdbcWaitlistDao(ConnectionProvider connectionProvider) {
        super(connectionProvider);
    }

    @Override
    public WaitlistEntry create(Connection conn, WaitlistEntry entry) throws SQLException {
        String sql = """
                INSERT INTO waitlist_entries (event_id, ticket_type_id, attendee_id, requested_quantity, status, notes)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = prepareInsert(conn, sql)) {
            ps.setLong(1, entry.getEventId());
            ps.setLong(2, entry.getTicketTypeId());
            ps.setLong(3, entry.getAttendeeId());
            ps.setInt(4, entry.getRequestedQuantity());
            ps.setString(5, entry.getStatus().name());
            setNullableString(ps, 6, entry.getNotes());
            ps.executeUpdate();
            entry.setId(extractGeneratedKey(ps));
            return entry;
        }
    }

    @Override
    public Optional<WaitlistEntry> findById(long id) {
        String sql = """
                SELECT w.*, e.title AS event_title, tt.name AS ticket_type_name, u.full_name AS attendee_name
                FROM waitlist_entries w
                JOIN events e ON e.id = w.event_id
                JOIN ticket_types tt ON tt.id = w.ticket_type_id
                JOIN users u ON u.id = w.attendee_id
                WHERE w.id = ?
                """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw translate("find waitlist entry", ex);
        }
    }

    @Override
    public Optional<WaitlistEntry> findActiveByTicketTypeAndAttendee(Connection conn, long ticketTypeId, long attendeeId)
            throws SQLException {
        String sql = """
                SELECT w.*, e.title AS event_title, tt.name AS ticket_type_name, u.full_name AS attendee_name
                FROM waitlist_entries w
                JOIN events e ON e.id = w.event_id
                JOIN ticket_types tt ON tt.id = w.ticket_type_id
                JOIN users u ON u.id = w.attendee_id
                WHERE w.ticket_type_id = ? AND w.attendee_id = ? AND w.status = 'WAITING'
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, ticketTypeId);
            ps.setLong(2, attendeeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public Optional<WaitlistEntry> findNextEligibleForUpdate(Connection conn, long ticketTypeId, int availableQuantity)
            throws SQLException {
        String sql = """
                SELECT w.*, e.title AS event_title, tt.name AS ticket_type_name, u.full_name AS attendee_name
                FROM waitlist_entries w
                JOIN events e ON e.id = w.event_id
                JOIN ticket_types tt ON tt.id = w.ticket_type_id
                JOIN users u ON u.id = w.attendee_id
                WHERE w.ticket_type_id = ? AND w.status = 'WAITING' AND w.requested_quantity <= ?
                ORDER BY w.joined_at ASC, w.id ASC
                LIMIT 1
                FOR UPDATE
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, ticketTypeId);
            ps.setInt(2, availableQuantity);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public List<WaitlistEntry> findByEventId(long eventId) {
        String sql = """
                SELECT w.*, e.title AS event_title, tt.name AS ticket_type_name, u.full_name AS attendee_name,
                       CASE WHEN w.status = 'WAITING' THEN (
                           SELECT COUNT(*) FROM waitlist_entries w2
                           WHERE w2.ticket_type_id = w.ticket_type_id
                             AND w2.status = 'WAITING'
                             AND (w2.joined_at < w.joined_at OR (w2.joined_at = w.joined_at AND w2.id <= w.id))
                       ) ELSE 0 END AS queue_pos
                FROM waitlist_entries w
                JOIN events e ON e.id = w.event_id
                JOIN ticket_types tt ON tt.id = w.ticket_type_id
                JOIN users u ON u.id = w.attendee_id
                WHERE w.event_id = ?
                ORDER BY FIELD(w.status, 'WAITING', 'PROMOTED', 'CANCELLED', 'EXPIRED'), w.joined_at ASC, w.id ASC
                """;
        return queryListWithPos(sql, eventId);
    }

    @Override
    public List<WaitlistEntry> findByAttendeeId(long attendeeId) {
        String sql = """
                SELECT w.*, e.title AS event_title, tt.name AS ticket_type_name, u.full_name AS attendee_name,
                       CASE WHEN w.status = 'WAITING' THEN (
                           SELECT COUNT(*) FROM waitlist_entries w2
                           WHERE w2.ticket_type_id = w.ticket_type_id
                             AND w2.status = 'WAITING'
                             AND (w2.joined_at < w.joined_at OR (w2.joined_at = w.joined_at AND w2.id <= w.id))
                       ) ELSE 0 END AS queue_pos
                FROM waitlist_entries w
                JOIN events e ON e.id = w.event_id
                JOIN ticket_types tt ON tt.id = w.ticket_type_id
                JOIN users u ON u.id = w.attendee_id
                WHERE w.attendee_id = ?
                ORDER BY w.joined_at DESC, w.id DESC
                """;
        return queryListWithPos(sql, attendeeId);
    }

    @Override
    public void updateStatus(Connection conn, long entryId, WaitlistStatus status, String notes) throws SQLException {
        String sql = """
                UPDATE waitlist_entries
                SET status = ?,
                    promoted_at = CASE WHEN ? = 'PROMOTED' THEN NOW() ELSE promoted_at END,
                    notes = COALESCE(?, notes)
                WHERE id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setString(2, status.name());
            setNullableString(ps, 3, notes);
            ps.setLong(4, entryId);
            ps.executeUpdate();
        }
    }

    @Override
    public int countWaitingAll() {
        String sql = "SELECT COUNT(*) FROM waitlist_entries WHERE status = 'WAITING'";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException ex) {
            throw translate("count waitlist entries", ex);
        }
    }

    @Override
    public int calculateQueuePosition(long ticketTypeId, long entryId) {
        String sql = """
                SELECT COUNT(*) FROM waitlist_entries w2
                JOIN waitlist_entries target ON target.id = ?
                WHERE w2.ticket_type_id = ?
                  AND w2.status = 'WAITING'
                  AND (w2.joined_at < target.joined_at OR (w2.joined_at = target.joined_at AND w2.id <= target.id))
                """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, entryId);
            ps.setLong(2, ticketTypeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            throw translate("calculate waitlist position", ex);
        }
    }

    private List<WaitlistEntry> queryListWithPos(String sql, long param) {
        List<WaitlistEntry> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    WaitlistEntry w = mapRow(rs);
                    w.setQueuePosition(rs.getInt("queue_pos"));
                    list.add(w);
                }
            }
            return list;
        } catch (SQLException ex) {
            throw translate("list waitlist entries", ex);
        }
    }

    private WaitlistEntry mapRow(ResultSet rs) throws SQLException {
        WaitlistEntry w = new WaitlistEntry();
        w.setId(rs.getLong("id"));
        w.setEventId(rs.getLong("event_id"));
        w.setTicketTypeId(rs.getLong("ticket_type_id"));
        w.setAttendeeId(rs.getLong("attendee_id"));
        w.setRequestedQuantity(rs.getInt("requested_quantity"));
        w.setStatus(WaitlistStatus.valueOf(rs.getString("status")));
        w.setJoinedAt(toLocalDateTime(rs.getTimestamp("joined_at")));
        w.setPromotedAt(toLocalDateTime(rs.getTimestamp("promoted_at")));
        w.setNotes(rs.getString("notes"));
        w.setEventTitle(rs.getString("event_title"));
        w.setTicketTypeName(rs.getString("ticket_type_name"));
        w.setAttendeeName(rs.getString("attendee_name"));
        return w;
    }
}
