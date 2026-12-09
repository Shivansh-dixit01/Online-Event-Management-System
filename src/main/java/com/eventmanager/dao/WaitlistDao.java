package com.eventmanager.dao;

import com.eventmanager.model.WaitlistEntry;
import com.eventmanager.model.WaitlistStatus;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface WaitlistDao {
    WaitlistEntry create(Connection conn, WaitlistEntry entry) throws SQLException;
    Optional<WaitlistEntry> findById(long id);
    Optional<WaitlistEntry> findActiveByTicketTypeAndAttendee(Connection conn, long ticketTypeId, long attendeeId) throws SQLException;
    Optional<WaitlistEntry> findNextEligibleForUpdate(Connection conn, long ticketTypeId, int availableQuantity) throws SQLException;
    List<WaitlistEntry> findByEventId(long eventId);
    List<WaitlistEntry> findByAttendeeId(long attendeeId);
    void updateStatus(Connection conn, long entryId, WaitlistStatus status, String notes) throws SQLException;
    int countWaitingAll();
    int calculateQueuePosition(long ticketTypeId, long entryId);
}
