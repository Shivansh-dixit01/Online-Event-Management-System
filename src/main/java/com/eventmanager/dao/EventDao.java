package com.eventmanager.dao;

import com.eventmanager.model.Event;
import com.eventmanager.model.EventStatus;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface EventDao {
    Optional<Event> findById(long id);
    List<Event> findApprovedEvents(String query, String category, String city, String sortBy);
    List<Event> findByOrganizer(long organizerId);
    List<Event> findAllForAdmin(EventStatus statusFilter, String query);
    List<String> findDistinctApprovedCategories();
    List<String> findDistinctApprovedCities();
    Event create(Event event);
    void update(Event event);
    void updateStatusAndReview(long eventId, EventStatus status, Long reviewerId, String decisionNote);
    Map<String, Integer> countByStatus();
    int countAll();
}
