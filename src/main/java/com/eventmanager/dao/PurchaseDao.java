package com.eventmanager.dao;

import com.eventmanager.model.AttendeeTicketView;
import com.eventmanager.model.EventSalesSummary;
import com.eventmanager.model.OrganizerEventStats;
import com.eventmanager.model.PaymentDemoRecord;
import com.eventmanager.model.PaymentStatus;
import com.eventmanager.model.TicketPurchase;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface PurchaseDao {
    TicketPurchase createPurchase(Connection conn, TicketPurchase purchase) throws SQLException;
    PaymentDemoRecord createDemoPayment(Connection conn, PaymentDemoRecord record) throws SQLException;
    Optional<TicketPurchase> findPurchaseByIdForUpdate(Connection conn, long purchaseId) throws SQLException;
    int countActivePurchasesForRegistration(Connection conn, long registrationId) throws SQLException;
    void markPurchaseCancelled(Connection conn, long purchaseId) throws SQLException;
    void markDemoPaymentStatus(Connection conn, long purchaseId, PaymentStatus status) throws SQLException;
    List<AttendeeTicketView> findAttendeeTickets(long attendeeId);
    Optional<AttendeeTicketView> findAttendeeTicketByPurchaseId(long purchaseId, long attendeeId);
    OrganizerEventStats loadOrganizerEventStats(long eventId);
    List<EventSalesSummary> loadAdminEventSalesSummaries();
    int countTotalActiveTicketsSold();
    BigDecimal sumTotalDemoRevenue();
    Map<String, Integer> loadTopEventTicketSales(int limit);
}
