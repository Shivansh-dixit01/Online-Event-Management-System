package com.eventmanager.dao;

import com.eventmanager.model.TicketType;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface TicketTypeDao {
    Optional<TicketType> findById(long id);
    Optional<TicketType> findByIdForUpdate(Connection conn, long id) throws SQLException;
    List<TicketType> findByEventId(long eventId);
    TicketType create(TicketType ticketType);
    void update(TicketType ticketType);
    void updateAvailableQuantity(Connection conn, long ticketTypeId, int newAvailableQuantity) throws SQLException;
    boolean deleteIfUnused(long ticketTypeId, long eventId);
}
