package com.eventmanager.dao.jdbc;

import com.eventmanager.config.ConnectionProvider;
import com.eventmanager.dao.RegistrationDao;
import com.eventmanager.model.Registration;
import com.eventmanager.model.RegistrationStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcRegistrationDao extends AbstractJdbcDao implements RegistrationDao {

    public JdbcRegistrationDao(ConnectionProvider connectionProvider) {
        super(connectionProvider);
    }

    @Override
    public Optional<Registration> findByEventAndAttendee(long eventId, long attendeeId) {
        try (Connection conn = getConnection()) {
            return findByEventAndAttendee(conn, eventId, attendeeId);
        } catch (SQLException ex) {
            throw translate("find registration", ex);
        }
    }

    @Override
    public Optional<Registration> findByEventAndAttendee(Connection conn, long eventId, long attendeeId) throws SQLException {
        String sql = """
                SELECT r.*, e.title AS event_title, u.full_name AS attendee_name, u.email AS attendee_email
                FROM registrations r
                JOIN events e ON e.id = r.event_id
                JOIN users u ON u.id = r.attendee_id
                WHERE r.event_id = ? AND r.attendee_id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, eventId);
            ps.setLong(2, attendeeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public List<Registration> findByEventId(long eventId) {
        String sql = """
                SELECT r.*, e.title AS event_title, u.full_name AS attendee_name, u.email AS attendee_email
                FROM registrations r
                JOIN events e ON e.id = r.event_id
                JOIN users u ON u.id = r.attendee_id
                WHERE r.event_id = ?
                ORDER BY r.registered_at DESC
                """;
        return queryList(sql, eventId);
    }

    @Override
    public List<Registration> findByAttendeeId(long attendeeId) {
        String sql = """
                SELECT r.*, e.title AS event_title, u.full_name AS attendee_name, u.email AS attendee_email
                FROM registrations r
                JOIN events e ON e.id = r.event_id
                JOIN users u ON u.id = r.attendee_id
                WHERE r.attendee_id = ?
                ORDER BY r.registered_at DESC
                """;
        return queryList(sql, attendeeId);
    }

    @Override
    public List<Long> findConfirmedAttendeeIdsByEvent(long eventId) {
        String sql = """
                SELECT DISTINCT attendee_id
                FROM registrations
                WHERE event_id = ? AND status = 'CONFIRMED'
                """;
        List<Long> ids = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getLong(1));
                }
            }
            return ids;
        } catch (SQLException ex) {
            throw translate("list confirmed attendees", ex);
        }
    }

    @Override
    public Registration upsertConfirmed(Connection conn, Registration registration) throws SQLException {
        Optional<Registration> existing = findByEventAndAttendee(conn, registration.getEventId(), registration.getAttendeeId());
        if (existing.isPresent()) {
            Registration reg = existing.get();
            String sql = """
                    UPDATE registrations
                    SET status = 'CONFIRMED', cancelled_at = NULL,
                        notes = COALESCE(?, notes), registered_at = NOW()
                    WHERE id = ?
                    """;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                setNullableString(ps, 1, registration.getNotes());
                ps.setLong(2, reg.getId());
                ps.executeUpdate();
            }
            reg.setStatus(RegistrationStatus.CONFIRMED);
            return reg;
        }

        String sql = """
                INSERT INTO registrations (event_id, attendee_id, registration_code, status, notes)
                VALUES (?, ?, ?, 'CONFIRMED', ?)
                """;
        try (PreparedStatement ps = prepareInsert(conn, sql)) {
            ps.setLong(1, registration.getEventId());
            ps.setLong(2, registration.getAttendeeId());
            ps.setString(3, registration.getRegistrationCode());
            setNullableString(ps, 4, registration.getNotes());
            ps.executeUpdate();
            registration.setId(extractGeneratedKey(ps));
            registration.setStatus(RegistrationStatus.CONFIRMED);
            return registration;
        }
    }

    @Override
    public void upsertWaitlisted(Connection conn, long eventId, long attendeeId, String registrationCode, String notes)
            throws SQLException {
        Optional<Registration> existing = findByEventAndAttendee(conn, eventId, attendeeId);
        if (existing.isPresent()) {
            if (existing.get().getStatus() == RegistrationStatus.CONFIRMED) {
                return;
            }
            String sql = "UPDATE registrations SET status = 'WAITLISTED', cancelled_at = NULL, notes = ? WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                setNullableString(ps, 1, notes);
                ps.setLong(2, existing.get().getId());
                ps.executeUpdate();
            }
            return;
        }

        String sql = """
                INSERT INTO registrations (event_id, attendee_id, registration_code, status, notes)
                VALUES (?, ?, ?, 'WAITLISTED', ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, eventId);
            ps.setLong(2, attendeeId);
            ps.setString(3, registrationCode);
            setNullableString(ps, 4, notes);
            ps.executeUpdate();
        }
    }

    @Override
    public void updateStatus(Connection conn, long registrationId, RegistrationStatus status) throws SQLException {
        String sql = """
                UPDATE registrations
                SET status = ?,
                    cancelled_at = CASE WHEN ? = 'CANCELLED' THEN NOW() ELSE NULL END
                WHERE id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setString(2, status.name());
            ps.setLong(3, registrationId);
            ps.executeUpdate();
        }
    }

    @Override
    public int countConfirmedAll() {
        String sql = "SELECT COUNT(*) FROM registrations WHERE status = 'CONFIRMED'";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException ex) {
            throw translate("count registrations", ex);
        }
    }

    private List<Registration> queryList(String sql, long idParam) {
        List<Registration> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, idParam);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException ex) {
            throw translate("list registrations", ex);
        }
    }

    private Registration mapRow(ResultSet rs) throws SQLException {
        Registration r = new Registration();
        r.setId(rs.getLong("id"));
        r.setEventId(rs.getLong("event_id"));
        r.setAttendeeId(rs.getLong("attendee_id"));
        r.setRegistrationCode(rs.getString("registration_code"));
        r.setStatus(RegistrationStatus.valueOf(rs.getString("status")));
        r.setNotes(rs.getString("notes"));
        r.setRegisteredAt(toLocalDateTime(rs.getTimestamp("registered_at")));
        r.setCancelledAt(toLocalDateTime(rs.getTimestamp("cancelled_at")));
        r.setEventTitle(rs.getString("event_title"));
        r.setAttendeeName(rs.getString("attendee_name"));
        r.setAttendeeEmail(rs.getString("attendee_email"));
        return r;
    }
}
