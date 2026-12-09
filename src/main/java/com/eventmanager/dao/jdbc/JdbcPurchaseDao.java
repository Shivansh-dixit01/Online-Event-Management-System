package com.eventmanager.dao.jdbc;

import com.eventmanager.config.ConnectionProvider;
import com.eventmanager.dao.PurchaseDao;
import com.eventmanager.model.AgeBand;
import com.eventmanager.model.AttendeeTicketView;
import com.eventmanager.model.EventSalesSummary;
import com.eventmanager.model.EventStatus;
import com.eventmanager.model.OrganizerEventStats;
import com.eventmanager.model.PaymentDemoRecord;
import com.eventmanager.model.PaymentStatus;
import com.eventmanager.model.RegistrationStatus;
import com.eventmanager.model.TicketPurchase;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class JdbcPurchaseDao extends AbstractJdbcDao implements PurchaseDao {

    public JdbcPurchaseDao(ConnectionProvider connectionProvider) {
        super(connectionProvider);
    }

    @Override
    public TicketPurchase createPurchase(Connection conn, TicketPurchase purchase) throws SQLException {
        String sql = """
                INSERT INTO ticket_purchases
                (registration_id, event_id, attendee_id, ticket_type_id, quantity, unit_price, total_amount, ticket_code, status)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = prepareInsert(conn, sql)) {
            ps.setLong(1, purchase.getRegistrationId());
            ps.setLong(2, purchase.getEventId());
            ps.setLong(3, purchase.getAttendeeId());
            ps.setLong(4, purchase.getTicketTypeId());
            ps.setInt(5, purchase.getQuantity());
            ps.setBigDecimal(6, purchase.getUnitPrice());
            ps.setBigDecimal(7, purchase.getTotalAmount());
            ps.setString(8, purchase.getTicketCode());
            ps.setString(9, purchase.getStatus());
            ps.executeUpdate();
            purchase.setId(extractGeneratedKey(ps));
            return purchase;
        }
    }

    @Override
    public PaymentDemoRecord createDemoPayment(Connection conn, PaymentDemoRecord record) throws SQLException {
        String sql = """
                INSERT INTO payment_demo_records
                (purchase_id, demo_reference, payment_channel, payer_display_name, amount, status, note)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = prepareInsert(conn, sql)) {
            ps.setLong(1, record.getPurchaseId());
            ps.setString(2, record.getDemoReference());
            ps.setString(3, record.getPaymentChannel());
            ps.setString(4, record.getPayerDisplayName());
            ps.setBigDecimal(5, record.getAmount());
            ps.setString(6, record.getStatus().name());
            ps.setString(7, record.getNote());
            ps.executeUpdate();
            record.setId(extractGeneratedKey(ps));
            return record;
        }
    }

    @Override
    public Optional<TicketPurchase> findPurchaseByIdForUpdate(Connection conn, long purchaseId) throws SQLException {
        String sql = "SELECT * FROM ticket_purchases WHERE id = ? FOR UPDATE";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, purchaseId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                TicketPurchase p = new TicketPurchase();
                p.setId(rs.getLong("id"));
                p.setRegistrationId(rs.getLong("registration_id"));
                p.setEventId(rs.getLong("event_id"));
                p.setAttendeeId(rs.getLong("attendee_id"));
                p.setTicketTypeId(rs.getLong("ticket_type_id"));
                p.setQuantity(rs.getInt("quantity"));
                p.setUnitPrice(rs.getBigDecimal("unit_price"));
                p.setTotalAmount(rs.getBigDecimal("total_amount"));
                p.setTicketCode(rs.getString("ticket_code"));
                p.setStatus(rs.getString("status"));
                p.setPurchasedAt(toLocalDateTime(rs.getTimestamp("purchased_at")));
                p.setCancelledAt(toLocalDateTime(rs.getTimestamp("cancelled_at")));
                return Optional.of(p);
            }
        }
    }

    @Override
    public int countActivePurchasesForRegistration(Connection conn, long registrationId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM ticket_purchases WHERE registration_id = ? AND status = 'ACTIVE'";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, registrationId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    @Override
    public void markPurchaseCancelled(Connection conn, long purchaseId) throws SQLException {
        String sql = "UPDATE ticket_purchases SET status = 'CANCELLED', cancelled_at = NOW() WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, purchaseId);
            ps.executeUpdate();
        }
    }

    @Override
    public void markDemoPaymentStatus(Connection conn, long purchaseId, PaymentStatus status) throws SQLException {
        String sql = "UPDATE payment_demo_records SET status = ? WHERE purchase_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setLong(2, purchaseId);
            ps.executeUpdate();
        }
    }

    @Override
    public List<AttendeeTicketView> findAttendeeTickets(long attendeeId) {
        String sql = """
                SELECT tp.id AS purchase_id, tp.registration_id, tp.event_id, tp.quantity, tp.unit_price,
                       tp.total_amount, tp.ticket_code, tp.status AS purchase_status, tp.purchased_at,
                       e.title AS event_title, e.event_date, e.start_time, e.venue, e.city,
                       r.registration_code, r.status AS registration_status,
                       tt.name AS ticket_type_name,
                       pdr.demo_reference, pdr.status AS payment_status
                FROM ticket_purchases tp
                JOIN events e ON e.id = tp.event_id
                JOIN registrations r ON r.id = tp.registration_id
                JOIN ticket_types tt ON tt.id = tp.ticket_type_id
                LEFT JOIN payment_demo_records pdr ON pdr.purchase_id = tp.id
                WHERE tp.attendee_id = ?
                ORDER BY tp.purchased_at DESC, tp.id DESC
                """;
        List<AttendeeTicketView> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, attendeeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapTicketView(rs));
                }
            }
            return list;
        } catch (SQLException ex) {
            throw translate("load attendee tickets", ex);
        }
    }

    @Override
    public Optional<AttendeeTicketView> findAttendeeTicketByPurchaseId(long purchaseId, long attendeeId) {
        String sql = """
                SELECT tp.id AS purchase_id, tp.registration_id, tp.event_id, tp.quantity, tp.unit_price,
                       tp.total_amount, tp.ticket_code, tp.status AS purchase_status, tp.purchased_at,
                       e.title AS event_title, e.event_date, e.start_time, e.venue, e.city,
                       r.registration_code, r.status AS registration_status,
                       tt.name AS ticket_type_name,
                       pdr.demo_reference, pdr.status AS payment_status
                FROM ticket_purchases tp
                JOIN events e ON e.id = tp.event_id
                JOIN registrations r ON r.id = tp.registration_id
                JOIN ticket_types tt ON tt.id = tp.ticket_type_id
                LEFT JOIN payment_demo_records pdr ON pdr.purchase_id = tp.id
                WHERE tp.id = ? AND tp.attendee_id = ?
                """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, purchaseId);
            ps.setLong(2, attendeeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapTicketView(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw translate("load ticket detail", ex);
        }
    }

    @Override
    public OrganizerEventStats loadOrganizerEventStats(long eventId) {
        OrganizerEventStats stats = new OrganizerEventStats();
        try (Connection conn = getConnection()) {
            // Registration counts
            String regSql = """
                    SELECT
                        SUM(CASE WHEN status = 'CONFIRMED' THEN 1 ELSE 0 END) AS confirmed_cnt,
                        SUM(CASE WHEN status = 'CANCELLED' THEN 1 ELSE 0 END) AS cancelled_cnt
                    FROM registrations WHERE event_id = ?
                    """;
            try (PreparedStatement ps = conn.prepareStatement(regSql)) {
                ps.setLong(1, eventId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        stats.setConfirmedRegistrations(rs.getInt("confirmed_cnt"));
                        stats.setCancelledRegistrations(rs.getInt("cancelled_cnt"));
                    }
                }
            }

            // Capacity & waitlist
            String capSql = "SELECT capacity FROM events WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(capSql)) {
                ps.setLong(1, eventId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        stats.setTotalCapacity(rs.getInt("capacity"));
                    }
                }
            }

            String waitSql = "SELECT COUNT(*) FROM waitlist_entries WHERE event_id = ? AND status = 'WAITING'";
            try (PreparedStatement ps = conn.prepareStatement(waitSql)) {
                ps.setLong(1, eventId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        stats.setWaitingCount(rs.getInt(1));
                    }
                }
            }

            // Sales by ticket type & total revenue
            String salesSql = """
                    SELECT tt.name,
                           COALESCE(SUM(CASE WHEN tp.status = 'ACTIVE' THEN tp.quantity ELSE 0 END), 0) AS qty_sold,
                           COALESCE(SUM(CASE WHEN tp.status = 'ACTIVE' THEN tp.total_amount ELSE 0 END), 0.00) AS revenue
                    FROM ticket_types tt
                    LEFT JOIN ticket_purchases tp ON tp.ticket_type_id = tt.id
                    WHERE tt.event_id = ?
                    GROUP BY tt.id, tt.name
                    ORDER BY tt.price ASC
                    """;
            BigDecimal totalRev = BigDecimal.ZERO;
            int totalSold = 0;
            try (PreparedStatement ps = conn.prepareStatement(salesSql)) {
                ps.setLong(1, eventId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        int qty = rs.getInt("qty_sold");
                        totalSold += qty;
                        BigDecimal rev = rs.getBigDecimal("revenue");
                        if (rev != null) {
                            totalRev = totalRev.add(rev);
                        }
                        stats.getSalesByTicketType().put(rs.getString("name"), qty);
                    }
                }
            }
            stats.setTotalTicketsSold(totalSold);
            stats.setTotalDemoRevenue(totalRev);

            // Privacy-conscious aggregate city distribution
            String citySql = """
                    SELECT COALESCE(NULLIF(TRIM(u.city), ''), 'Not provided') AS city_bucket, COUNT(*) AS cnt
                    FROM registrations r
                    JOIN users u ON u.id = r.attendee_id
                    WHERE r.event_id = ? AND r.status = 'CONFIRMED'
                    GROUP BY city_bucket
                    ORDER BY cnt DESC, city_bucket ASC
                    """;
            try (PreparedStatement ps = conn.prepareStatement(citySql)) {
                ps.setLong(1, eventId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        stats.getCityDistribution().put(rs.getString("city_bucket"), rs.getInt("cnt"));
                    }
                }
            }

            // Privacy-conscious aggregate age-band distribution
            String ageSql = """
                    SELECT u.age_band, COUNT(*) AS cnt
                    FROM registrations r
                    JOIN users u ON u.id = r.attendee_id
                    WHERE r.event_id = ? AND r.status = 'CONFIRMED'
                    GROUP BY u.age_band
                    ORDER BY cnt DESC
                    """;
            try (PreparedStatement ps = conn.prepareStatement(ageSql)) {
                ps.setLong(1, eventId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        AgeBand band = AgeBand.valueOf(rs.getString("age_band"));
                        stats.getAgeBandDistribution().put(band.getLabel(), rs.getInt("cnt"));
                    }
                }
            }

            return stats;
        } catch (SQLException ex) {
            throw translate("load organizer event statistics", ex);
        }
    }

    @Override
    public List<EventSalesSummary> loadAdminEventSalesSummaries() {
        String sql = """
                SELECT e.id AS event_id, e.title AS event_title, org.full_name AS organizer_name, e.status,
                       (SELECT COUNT(*) FROM registrations r WHERE r.event_id = e.id AND r.status = 'CONFIRMED') AS confirmed_regs,
                       COALESCE(SUM(CASE WHEN tp.status = 'ACTIVE' THEN tp.quantity ELSE 0 END), 0) AS tickets_sold,
                       COALESCE(SUM(CASE WHEN tp.status = 'ACTIVE' THEN tp.total_amount ELSE 0.00 END), 0.00) AS demo_revenue
                FROM events e
                JOIN users org ON org.id = e.organizer_id
                LEFT JOIN ticket_purchases tp ON tp.event_id = e.id
                GROUP BY e.id, e.title, org.full_name, e.status
                ORDER BY tickets_sold DESC, e.id DESC
                """;
        List<EventSalesSummary> list = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                EventSalesSummary row = new EventSalesSummary();
                row.setEventId(rs.getLong("event_id"));
                row.setEventTitle(rs.getString("event_title"));
                row.setOrganizerName(rs.getString("organizer_name"));
                row.setStatus(EventStatus.valueOf(rs.getString("status")));
                row.setConfirmedRegistrations(rs.getInt("confirmed_regs"));
                row.setTicketsSold(rs.getInt("tickets_sold"));
                row.setDemoRevenue(rs.getBigDecimal("demo_revenue"));
                list.add(row);
            }
            return list;
        } catch (SQLException ex) {
            throw translate("load admin sales summaries", ex);
        }
    }

    @Override
    public int countTotalActiveTicketsSold() {
        String sql = "SELECT COALESCE(SUM(quantity), 0) FROM ticket_purchases WHERE status = 'ACTIVE'";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException ex) {
            throw translate("count sold tickets", ex);
        }
    }

    @Override
    public BigDecimal sumTotalDemoRevenue() {
        String sql = "SELECT COALESCE(SUM(total_amount), 0.00) FROM ticket_purchases WHERE status = 'ACTIVE'";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                BigDecimal val = rs.getBigDecimal(1);
                return val == null ? BigDecimal.ZERO : val;
            }
            return BigDecimal.ZERO;
        } catch (SQLException ex) {
            throw translate("sum demo revenue", ex);
        }
    }

    @Override
    public Map<String, Integer> loadTopEventTicketSales(int limit) {
        String sql = """
                SELECT e.title, COALESCE(SUM(CASE WHEN tp.status = 'ACTIVE' THEN tp.quantity ELSE 0 END), 0) AS sold
                FROM events e
                LEFT JOIN ticket_purchases tp ON tp.event_id = e.id
                GROUP BY e.id, e.title
                ORDER BY sold DESC, e.id ASC
                LIMIT ?
                """;
        Map<String, Integer> map = new LinkedHashMap<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getString("title"), rs.getInt("sold"));
                }
            }
            return map;
        } catch (SQLException ex) {
            throw translate("load chart ticket sales", ex);
        }
    }

    private AttendeeTicketView mapTicketView(ResultSet rs) throws SQLException {
        AttendeeTicketView v = new AttendeeTicketView();
        v.setPurchaseId(rs.getLong("purchase_id"));
        v.setRegistrationId(rs.getLong("registration_id"));
        v.setEventId(rs.getLong("event_id"));
        v.setEventTitle(rs.getString("event_title"));
        Date d = rs.getDate("event_date");
        v.setEventDate(d == null ? null : d.toLocalDate());
        Time t = rs.getTime("start_time");
        v.setStartTime(t == null ? null : t.toLocalTime());
        v.setVenue(rs.getString("venue"));
        v.setCity(rs.getString("city"));
        v.setRegistrationCode(rs.getString("registration_code"));
        v.setRegistrationStatus(RegistrationStatus.valueOf(rs.getString("registration_status")));
        v.setTicketTypeName(rs.getString("ticket_type_name"));
        v.setQuantity(rs.getInt("quantity"));
        v.setUnitPrice(rs.getBigDecimal("unit_price"));
        v.setTotalAmount(rs.getBigDecimal("total_amount"));
        v.setTicketCode(rs.getString("ticket_code"));
        v.setPurchaseStatus(rs.getString("purchase_status"));
        v.setPurchasedAt(toLocalDateTime(rs.getTimestamp("purchased_at")));
        v.setDemoReference(rs.getString("demo_reference"));
        String ps = rs.getString("payment_status");
        v.setPaymentStatus(ps == null ? PaymentStatus.DEMO_PAID : PaymentStatus.valueOf(ps));
        return v;
    }
}
