package com.eventmanager.dao.jdbc;

import com.eventmanager.config.ConnectionProvider;
import com.eventmanager.dao.EventDao;
import com.eventmanager.model.Event;
import com.eventmanager.model.EventStatus;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.sql.Types;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class JdbcEventDao extends AbstractJdbcDao implements EventDao {

    private static final String EVENT_SELECT = """
            SELECT e.*,
                   org.full_name AS organizer_name,
                   rev.full_name AS reviewer_name,
                   COALESCE(MIN(tt.price), 0.00) AS min_ticket_price,
                   COALESCE(SUM(tt.available_quantity), 0) AS total_tickets_available,
                   COALESCE(SUM(tt.total_quantity - tt.available_quantity), 0) AS total_tickets_sold
            FROM events e
            JOIN users org ON org.id = e.organizer_id
            LEFT JOIN users rev ON rev.id = e.reviewed_by
            LEFT JOIN ticket_types tt ON tt.event_id = e.id
            """;

    private static final String EVENT_GROUP_BY = " GROUP BY e.id, org.full_name, rev.full_name ";

    public JdbcEventDao(ConnectionProvider connectionProvider) {
        super(connectionProvider);
    }

    @Override
    public Optional<Event> findById(long id) {
        String sql = EVENT_SELECT + " WHERE e.id = ? " + EVENT_GROUP_BY;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw translate("load event", ex);
        }
    }

    @Override
    public List<Event> findApprovedEvents(String query, String category, String city, String sortBy) {
        StringBuilder sql = new StringBuilder(EVENT_SELECT).append(" WHERE e.status = 'APPROVED' ");
        List<Object> params = new ArrayList<>();

        if (query != null && !query.isBlank()) {
            sql.append(" AND (LOWER(e.title) LIKE ? OR LOWER(e.description) LIKE ? OR LOWER(e.venue) LIKE ?)");
            String like = "%" + query.trim().toLowerCase() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (category != null && !category.isBlank()) {
            sql.append(" AND LOWER(e.category) = LOWER(?)");
            params.add(category.trim());
        }
        if (city != null && !city.isBlank()) {
            sql.append(" AND LOWER(e.city) = LOWER(?)");
            params.add(city.trim());
        }

        sql.append(EVENT_GROUP_BY);

        String orderClause = switch (sortBy == null ? "" : sortBy) {
            case "date_desc" -> " ORDER BY e.event_date DESC, e.start_time DESC";
            case "price_asc" -> " ORDER BY min_ticket_price ASC, e.event_date ASC";
            case "popular" -> " ORDER BY total_tickets_sold DESC, e.event_date ASC";
            default -> " ORDER BY e.event_date ASC, e.start_time ASC";
        };
        sql.append(orderClause);

        return executeQueryList(sql.toString(), params);
    }

    @Override
    public List<Event> findByOrganizer(long organizerId) {
        String sql = EVENT_SELECT + " WHERE e.organizer_id = ? " + EVENT_GROUP_BY
                + " ORDER BY e.event_date ASC, e.id DESC";
        return executeQueryList(sql, List.of(organizerId));
    }

    @Override
    public List<Event> findAllForAdmin(EventStatus statusFilter, String query) {
        StringBuilder sql = new StringBuilder(EVENT_SELECT).append(" WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (statusFilter != null) {
            sql.append(" AND e.status = ? ");
            params.add(statusFilter.name());
        }
        if (query != null && !query.isBlank()) {
            sql.append(" AND (LOWER(e.title) LIKE ? OR LOWER(org.full_name) LIKE ? OR LOWER(e.city) LIKE ?) ");
            String like = "%" + query.trim().toLowerCase() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        sql.append(EVENT_GROUP_BY)
                .append(" ORDER BY FIELD(e.status, 'PENDING_APPROVAL', 'APPROVED', 'DRAFT', 'REJECTED', 'CANCELLED'), e.event_date ASC");
        return executeQueryList(sql.toString(), params);
    }

    @Override
    public List<String> findDistinctApprovedCategories() {
        return findDistinctColumn("category");
    }

    @Override
    public List<String> findDistinctApprovedCities() {
        return findDistinctColumn("city");
    }

    private List<String> findDistinctColumn(String column) {
        String sql = "SELECT DISTINCT " + column + " FROM events WHERE status = 'APPROVED' ORDER BY " + column + " ASC";
        List<String> values = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                values.add(rs.getString(1));
            }
            return values;
        } catch (SQLException ex) {
            throw translate("load event filters", ex);
        }
    }

    @Override
    public Event create(Event event) {
        String sql = """
                INSERT INTO events (
                    organizer_id, title, category, description, event_date, start_time, end_time,
                    registration_deadline, venue, city, capacity, status
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = getConnection();
             PreparedStatement ps = prepareInsert(conn, sql)) {
            ps.setLong(1, event.getOrganizerId());
            ps.setString(2, event.getTitle());
            ps.setString(3, event.getCategory());
            ps.setString(4, event.getDescription());
            ps.setDate(5, Date.valueOf(event.getEventDate()));
            ps.setTime(6, Time.valueOf(event.getStartTime()));
            if (event.getEndTime() == null) {
                ps.setNull(7, Types.TIME);
            } else {
                ps.setTime(7, Time.valueOf(event.getEndTime()));
            }
            ps.setTimestamp(8, toTimestamp(event.getRegistrationDeadline()));
            ps.setString(9, event.getVenue());
            ps.setString(10, event.getCity());
            ps.setInt(11, event.getCapacity());
            ps.setString(12, event.getStatus().name());
            ps.executeUpdate();
            event.setId(extractGeneratedKey(ps));
            return event;
        } catch (SQLException ex) {
            throw translate("create event", ex);
        }
    }

    @Override
    public void update(Event event) {
        String sql = """
                UPDATE events
                SET title = ?, category = ?, description = ?, event_date = ?, start_time = ?, end_time = ?,
                    registration_deadline = ?, venue = ?, city = ?, capacity = ?, status = ?
                WHERE id = ? AND organizer_id = ?
                """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, event.getTitle());
            ps.setString(2, event.getCategory());
            ps.setString(3, event.getDescription());
            ps.setDate(4, Date.valueOf(event.getEventDate()));
            ps.setTime(5, Time.valueOf(event.getStartTime()));
            if (event.getEndTime() == null) {
                ps.setNull(6, Types.TIME);
            } else {
                ps.setTime(6, Time.valueOf(event.getEndTime()));
            }
            ps.setTimestamp(7, toTimestamp(event.getRegistrationDeadline()));
            ps.setString(8, event.getVenue());
            ps.setString(9, event.getCity());
            ps.setInt(10, event.getCapacity());
            ps.setString(11, event.getStatus().name());
            ps.setLong(12, event.getId());
            ps.setLong(13, event.getOrganizerId());
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw translate("update event", ex);
        }
    }

    @Override
    public void updateStatusAndReview(long eventId, EventStatus status, Long reviewerId, String decisionNote) {
        String sql = """
                UPDATE events
                SET status = ?, reviewed_by = ?, review_decision_note = ?,
                    reviewed_at = CASE WHEN ? IS NOT NULL THEN NOW() ELSE reviewed_at END
                WHERE id = ?
                """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            setNullableLong(ps, 2, reviewerId);
            setNullableString(ps, 3, decisionNote);
            setNullableLong(ps, 4, reviewerId);
            ps.setLong(5, eventId);
            ps.executeUpdate();
        } catch (SQLException ex) {
            throw translate("update event approval status", ex);
        }
    }

    @Override
    public Map<String, Integer> countByStatus() {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (EventStatus s : EventStatus.values()) {
            counts.put(s.getLabel(), 0);
        }
        String sql = "SELECT status, COUNT(*) AS cnt FROM events GROUP BY status";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                EventStatus st = EventStatus.valueOf(rs.getString("status"));
                counts.put(st.getLabel(), rs.getInt("cnt"));
            }
            return counts;
        } catch (SQLException ex) {
            throw translate("summarize event statuses", ex);
        }
    }

    @Override
    public int countAll() {
        String sql = "SELECT COUNT(*) FROM events";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException ex) {
            throw translate("count events", ex);
        }
    }

    private List<Event> executeQueryList(String sql, List<Object> params) {
        List<Event> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException ex) {
            throw translate("query events", ex);
        }
    }

    private Event mapRow(ResultSet rs) throws SQLException {
        Event e = new Event();
        e.setId(rs.getLong("id"));
        e.setOrganizerId(rs.getLong("organizer_id"));
        e.setOrganizerName(rs.getString("organizer_name"));
        e.setTitle(rs.getString("title"));
        e.setCategory(rs.getString("category"));
        e.setDescription(rs.getString("description"));
        Date d = rs.getDate("event_date");
        e.setEventDate(d == null ? null : d.toLocalDate());
        Time st = rs.getTime("start_time");
        e.setStartTime(st == null ? null : st.toLocalTime());
        Time et = rs.getTime("end_time");
        e.setEndTime(et == null ? null : et.toLocalTime());
        e.setRegistrationDeadline(toLocalDateTime(rs.getTimestamp("registration_deadline")));
        e.setVenue(rs.getString("venue"));
        e.setCity(rs.getString("city"));
        e.setCapacity(rs.getInt("capacity"));
        e.setStatus(EventStatus.valueOf(rs.getString("status")));
        long rev = rs.getLong("reviewed_by");
        e.setReviewedBy(rs.wasNull() ? null : rev);
        e.setReviewerName(rs.getString("reviewer_name"));
        e.setReviewDecisionNote(rs.getString("review_decision_note"));
        e.setReviewedAt(toLocalDateTime(rs.getTimestamp("reviewed_at")));
        e.setCreatedAt(toLocalDateTime(rs.getTimestamp("created_at")));
        e.setUpdatedAt(toLocalDateTime(rs.getTimestamp("updated_at")));
        e.setMinTicketPrice(rs.getBigDecimal("min_ticket_price"));
        e.setTotalTicketsAvailable(rs.getInt("total_tickets_available"));
        e.setTotalTicketsSold(rs.getInt("total_tickets_sold"));
        return e;
    }
}
