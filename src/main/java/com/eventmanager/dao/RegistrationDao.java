package com.eventmanager.dao;

import com.eventmanager.model.Registration;
import com.eventmanager.model.RegistrationStatus;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface RegistrationDao {
    Optional<Registration> findByEventAndAttendee(long eventId, long attendeeId);
    Optional<Registration> findByEventAndAttendee(Connection conn, long eventId, long attendeeId) throws SQLException;
    List<Registration> findByEventId(long eventId);
    List<Registration> findByAttendeeId(long attendeeId);
    List<Long> findConfirmedAttendeeIdsByEvent(long eventId);
    Registration upsertConfirmed(Connection conn, Registration registration) throws SQLException;
    void upsertWaitlisted(Connection conn, long eventId, long attendeeId, String registrationCode, String notes) throws SQLException;
    void updateStatus(Connection conn, long registrationId, RegistrationStatus status) throws SQLException;
    int countConfirmedAll();
}
