package com.eventmanager.service;

import com.eventmanager.config.TransactionCallback;
import com.eventmanager.config.TransactionManager;
import com.eventmanager.dao.*;
import com.eventmanager.exception.BusinessRuleException;
import com.eventmanager.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class TicketingAndWaitlistServiceTest {

    private FakeEventDao eventDao;
    private FakeTicketTypeDao ticketTypeDao;
    private FakePurchaseDao purchaseDao;
    private FakeWaitlistDao waitlistDao;
    private FakeNotificationDao notificationDao;
    private TicketingAndWaitlistService service;

    private User attendee1;
    private User attendee2;
    private Event approvedEvent;
    private TicketType tier;

    @BeforeEach
    void setUp() {
        TransactionManager directTx = new TransactionManager() {
            @Override
            public <T> T executeInTransaction(TransactionCallback<T> callback) {
                try {
                    return callback.doInTransaction(null);
                } catch (SQLException ex) {
                    throw new RuntimeException(ex);
                }
            }
        };

        eventDao = new FakeEventDao();
        ticketTypeDao = new FakeTicketTypeDao();
        FakeRegistrationDao registrationDao = new FakeRegistrationDao();
        purchaseDao = new FakePurchaseDao(eventDao, registrationDao, ticketTypeDao);
        waitlistDao = new FakeWaitlistDao();
        notificationDao = new FakeNotificationDao();
        AuthAndUserServiceTest.InMemoryActivityDao activityDao = new AuthAndUserServiceTest.InMemoryActivityDao();
        AuthAndUserServiceTest.InMemorySettingDao settingDao = new AuthAndUserServiceTest.InMemorySettingDao();
        settingDao.upsert(new SystemSetting("auto_promote_waitlist", "true", "Auto promote"));
        SettingService settingService = new SettingService(settingDao, activityDao);

        service = new TicketingAndWaitlistService(
                directTx, eventDao, ticketTypeDao, registrationDao,
                purchaseDao, waitlistDao, notificationDao, activityDao, settingService);

        attendee1 = makeAttendee(10L, "Aarav");
        attendee2 = makeAttendee(11L, "Priya");

        approvedEvent = new Event();
        approvedEvent.setId(1L);
        approvedEvent.setOrganizerId(2L);
        approvedEvent.setTitle("Architecture Summit");
        approvedEvent.setEventDate(LocalDate.now().plusDays(10));
        approvedEvent.setStartTime(LocalTime.of(10, 0));
        approvedEvent.setRegistrationDeadline(LocalDateTime.now().plusDays(8));
        approvedEvent.setVenue("Main Hall");
        approvedEvent.setCity("Bengaluru");
        approvedEvent.setCapacity(2);
        approvedEvent.setStatus(EventStatus.APPROVED);
        eventDao.store.put(1L, approvedEvent);

        tier = new TicketType();
        tier.setId(100L);
        tier.setEventId(1L);
        tier.setName("Workshop Seat");
        tier.setPrice(new BigDecimal("500.00"));
        tier.setTotalQuantity(2);
        tier.setAvailableQuantity(2);
        tier.setMaxPerOrder(2);
        ticketTypeDao.store.put(100L, tier);
    }

    @Test
    void fullPurchaseWaitlistAndTransactionalPromotionLifecycle() {
        // 1. Attendee 1 buys all 2 seats
        AttendeeTicketView purchase = service.purchaseTickets(attendee1, 1L, 100L, 2, "Front row", "DEMO_WALLET");
        assertEquals(0, tier.getAvailableQuantity());
        assertEquals(PaymentStatus.DEMO_PAID, purchase.getPaymentStatus());

        // 2. Attendee 2 cannot buy when sold out
        assertThrows(BusinessRuleException.class, () ->
                service.purchaseTickets(attendee2, 1L, 100L, 1, null, "DEMO_WALLET"));

        // 3. Attendee 2 joins waitlist for 1 seat
        WaitlistEntry wl = service.joinWaitlist(attendee2, 1L, 100L, 1, "Ready anytime");
        assertEquals(1, wl.getQueuePosition());
        assertEquals(WaitlistStatus.WAITING, wl.getStatus());

        // 4. Attendee 1 cancels -> inventory restores (2) and Attendee 2 is auto-promoted (1 left)
        int promoted = service.cancelPurchaseAndPromoteWaitlist(attendee1, purchase.getPurchaseId());
        assertEquals(1, promoted);
        assertEquals(WaitlistStatus.PROMOTED, waitlistDao.findById(wl.getId()).orElseThrow().getStatus());
        assertEquals(1, tier.getAvailableQuantity());

        // 5. Verify Attendee 2 received a WAITLIST promotion notification and active ticket
        assertTrue(notificationDao.items.stream().anyMatch(n ->
                n.getUserId().equals(attendee2.getId())
                        && n.getCategory() == NotificationCategory.WAITLIST
                        && n.getTitle().contains("Promoted")));
        assertEquals(1, purchaseDao.findAttendeeTickets(attendee2.getId()).size());
    }

    @Test
    void unapprovedEventsCannotAcceptTicketPurchases() {
        approvedEvent.setStatus(EventStatus.PENDING_APPROVAL);
        assertThrows(BusinessRuleException.class, () ->
                service.purchaseTickets(attendee1, 1L, 100L, 1, null, "DEMO_WALLET"));
    }

    private User makeAttendee(long id, String name) {
        User u = new User();
        u.setId(id);
        u.setFullName(name);
        u.setEmail(name.toLowerCase() + "@example.com");
        u.setRole(Role.ATTENDEE);
        u.setStatus(UserStatus.ACTIVE);
        return u;
    }

    static class FakeEventDao implements EventDao {
        final Map<Long, Event> store = new HashMap<>();
        @Override public Optional<Event> findById(long id) { return Optional.ofNullable(store.get(id)); }
        @Override public List<Event> findApprovedEvents(String q, String c, String city, String sort) { return List.of(); }
        @Override public List<Event> findByOrganizer(long organizerId) { return List.of(); }
        @Override public List<Event> findAllForAdmin(EventStatus s, String q) { return List.of(); }
        @Override public List<String> findDistinctApprovedCategories() { return List.of(); }
        @Override public List<String> findDistinctApprovedCities() { return List.of(); }
        @Override public Event create(Event e) { return e; }
        @Override public void update(Event e) {}
        @Override public void updateStatusAndReview(long id, EventStatus s, Long rev, String note) {}
        @Override public Map<String, Integer> countByStatus() { return Map.of(); }
        @Override public int countAll() { return store.size(); }
    }

    static class FakeTicketTypeDao implements TicketTypeDao {
        final Map<Long, TicketType> store = new HashMap<>();
        @Override public Optional<TicketType> findById(long id) { return Optional.ofNullable(store.get(id)); }
        @Override public Optional<TicketType> findByIdForUpdate(Connection c, long id) { return Optional.ofNullable(store.get(id)); }
        @Override public List<TicketType> findByEventId(long eventId) { return List.of(); }
        @Override public TicketType create(TicketType t) { return t; }
        @Override public void update(TicketType t) {}
        @Override public void updateAvailableQuantity(Connection c, long id, int qty) { store.get(id).setAvailableQuantity(qty); }
        @Override public boolean deleteIfUnused(long id, long eventId) { return false; }
    }

    static class FakeRegistrationDao implements RegistrationDao {
        final Map<Long, Registration> store = new HashMap<>();
        long seq = 1;
        @Override public Optional<Registration> findByEventAndAttendee(long e, long a) {
            return store.values().stream().filter(r -> r.getEventId() == e && r.getAttendeeId() == a).findFirst();
        }
        @Override public Optional<Registration> findByEventAndAttendee(Connection c, long e, long a) { return findByEventAndAttendee(e, a); }
        @Override public List<Registration> findByEventId(long eventId) { return List.of(); }
        @Override public List<Registration> findByAttendeeId(long attendeeId) { return List.of(); }
        @Override public List<Long> findConfirmedAttendeeIdsByEvent(long eventId) { return List.of(); }
        @Override public Registration upsertConfirmed(Connection c, Registration r) {
            r.setId(seq++);
            r.setStatus(RegistrationStatus.CONFIRMED);
            store.put(r.getId(), r);
            return r;
        }
        @Override public void upsertWaitlisted(Connection c, long e, long a, String code, String notes) {}
        @Override public void updateStatus(Connection c, long id, RegistrationStatus s) { store.get(id).setStatus(s); }
        @Override public int countConfirmedAll() { return store.size(); }
    }

    static class FakePurchaseDao implements PurchaseDao {
        final Map<Long, TicketPurchase> purchases = new LinkedHashMap<>();
        final Map<Long, PaymentDemoRecord> payments = new LinkedHashMap<>();
        final FakeEventDao eventDao;
        final FakeRegistrationDao regDao;
        final FakeTicketTypeDao tierDao;
        long pSeq = 1;
        long dSeq = 1;

        FakePurchaseDao(FakeEventDao e, FakeRegistrationDao r, FakeTicketTypeDao t) {
            this.eventDao = e; this.regDao = r; this.tierDao = t;
        }
        @Override public TicketPurchase createPurchase(Connection c, TicketPurchase p) {
            p.setId(pSeq++); purchases.put(p.getId(), p); return p;
        }
        @Override public PaymentDemoRecord createDemoPayment(Connection c, PaymentDemoRecord r) {
            r.setId(dSeq++); payments.put(r.getPurchaseId(), r); return r;
        }
        @Override public Optional<TicketPurchase> findPurchaseByIdForUpdate(Connection c, long id) {
            return Optional.ofNullable(purchases.get(id));
        }
        @Override public int countActivePurchasesForRegistration(Connection c, long regId) {
            return (int) purchases.values().stream().filter(p -> p.getRegistrationId() == regId && p.isActive()).count();
        }
        @Override public void markPurchaseCancelled(Connection c, long id) { purchases.get(id).setStatus("CANCELLED"); }
        @Override public void markDemoPaymentStatus(Connection c, long pid, PaymentStatus s) { payments.get(pid).setStatus(s); }
        @Override public List<AttendeeTicketView> findAttendeeTickets(long attendeeId) {
            return purchases.values().stream()
                    .filter(p -> p.getAttendeeId() == attendeeId)
                    .map(this::toView)
                    .toList();
        }
        @Override public Optional<AttendeeTicketView> findAttendeeTicketByPurchaseId(long pid, long aid) {
            TicketPurchase p = purchases.get(pid);
            return (p != null && p.getAttendeeId() == aid) ? Optional.of(toView(p)) : Optional.empty();
        }
        private AttendeeTicketView toView(TicketPurchase p) {
            AttendeeTicketView v = new AttendeeTicketView();
            v.setPurchaseId(p.getId());
            v.setEventId(p.getEventId());
            v.setEventTitle(eventDao.store.get(p.getEventId()).getTitle());
            v.setTicketTypeName(tierDao.store.get(p.getTicketTypeId()).getName());
            v.setTicketCode(p.getTicketCode());
            v.setPurchaseStatus(p.getStatus());
            PaymentDemoRecord pay = payments.get(p.getId());
            v.setDemoReference(pay.getDemoReference());
            v.setPaymentStatus(pay.getStatus());
            return v;
        }
        @Override public OrganizerEventStats loadOrganizerEventStats(long eventId) { return new OrganizerEventStats(); }
        @Override public List<EventSalesSummary> loadAdminEventSalesSummaries() { return List.of(); }
        @Override public int countTotalActiveTicketsSold() { return 0; }
        @Override public BigDecimal sumTotalDemoRevenue() { return BigDecimal.ZERO; }
        @Override public Map<String, Integer> loadTopEventTicketSales(int limit) { return Map.of(); }
    }

    static class FakeWaitlistDao implements WaitlistDao {
        final Map<Long, WaitlistEntry> store = new LinkedHashMap<>();
        long seq = 1;
        @Override public WaitlistEntry create(Connection c, WaitlistEntry e) {
            e.setId(seq++);
            e.setAttendeeName("Attendee#" + e.getAttendeeId());
            store.put(e.getId(), e);
            return e;
        }
        @Override public Optional<WaitlistEntry> findById(long id) { return Optional.ofNullable(store.get(id)); }
        @Override public Optional<WaitlistEntry> findActiveByTicketTypeAndAttendee(Connection c, long tid, long aid) {
            return store.values().stream()
                    .filter(w -> w.getTicketTypeId() == tid && w.getAttendeeId() == aid && w.getStatus() == WaitlistStatus.WAITING)
                    .findFirst();
        }
        @Override public Optional<WaitlistEntry> findNextEligibleForUpdate(Connection c, long tid, int avail) {
            return store.values().stream()
                    .filter(w -> w.getTicketTypeId() == tid && w.getStatus() == WaitlistStatus.WAITING && w.getRequestedQuantity() <= avail)
                    .findFirst();
        }
        @Override public List<WaitlistEntry> findByEventId(long eventId) { return List.of(); }
        @Override public List<WaitlistEntry> findByAttendeeId(long attendeeId) { return List.of(); }
        @Override public void updateStatus(Connection c, long id, WaitlistStatus s, String notes) {
            store.get(id).setStatus(s);
        }
        @Override public int countWaitingAll() { return 0; }
        @Override public int calculateQueuePosition(long tid, long entryId) { return 1; }
    }

    static class FakeNotificationDao implements NotificationDao {
        final List<Notification> items = new ArrayList<>();
        @Override public Notification create(Notification n) { items.add(n); return n; }
        @Override public Notification create(Connection c, Notification n) { items.add(n); return n; }
        @Override public List<Notification> findByUserId(long uid, int limit) { return items; }
        @Override public int countUnreadByUserId(long uid) { return items.size(); }
        @Override public void markAsRead(long id, long uid) {}
        @Override public void markAllAsRead(long uid) {}
    }
}
