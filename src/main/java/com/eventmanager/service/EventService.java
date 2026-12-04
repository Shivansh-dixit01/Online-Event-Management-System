package com.eventmanager.service;

import com.eventmanager.dao.ActivityDao;
import com.eventmanager.dao.EventDao;
import com.eventmanager.dao.NotificationDao;
import com.eventmanager.dao.PurchaseDao;
import com.eventmanager.dao.RegistrationDao;
import com.eventmanager.dao.TicketTypeDao;
import com.eventmanager.dao.WaitlistDao;
import com.eventmanager.exception.AuthorizationException;
import com.eventmanager.exception.BusinessRuleException;
import com.eventmanager.exception.ResourceNotFoundException;
import com.eventmanager.exception.ValidationException;
import com.eventmanager.model.ActivityType;
import com.eventmanager.model.Event;
import com.eventmanager.model.EventStatus;
import com.eventmanager.model.Notification;
import com.eventmanager.model.NotificationCategory;
import com.eventmanager.model.OrganizerEventStats;
import com.eventmanager.model.Registration;
import com.eventmanager.model.SystemActivity;
import com.eventmanager.model.TicketType;
import com.eventmanager.model.User;
import com.eventmanager.model.WaitlistEntry;
import com.eventmanager.util.ValidationUtil;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public class EventService {
    private final EventDao eventDao;
    private final TicketTypeDao ticketTypeDao;
    private final RegistrationDao registrationDao;
    private final PurchaseDao purchaseDao;
    private final NotificationDao notificationDao;
    private final ActivityDao activityDao;
    private final WaitlistDao waitlistDao;

    public EventService(
            EventDao eventDao,
            TicketTypeDao ticketTypeDao,
            RegistrationDao registrationDao,
            PurchaseDao purchaseDao,
            NotificationDao notificationDao,
            ActivityDao activityDao,
            WaitlistDao waitlistDao) {
        this.eventDao = eventDao;
        this.ticketTypeDao = ticketTypeDao;
        this.registrationDao = registrationDao;
        this.purchaseDao = purchaseDao;
        this.notificationDao = notificationDao;
        this.activityDao = activityDao;
        this.waitlistDao = waitlistDao;
    }

    public List<Event> browseApprovedEvents(String query, String category, String city, String sortBy) {
        return eventDao.findApprovedEvents(query, category, city, sortBy);
    }

    public List<String> getApprovedCategories() {
        return eventDao.findDistinctApprovedCategories();
    }

    public List<String> getApprovedCities() {
        return eventDao.findDistinctApprovedCities();
    }

    public Event getEventById(long eventId) {
        return eventDao.findById(eventId).orElseThrow(() -> new ResourceNotFoundException("Event not found."));
    }

    public Event getOwnedEvent(long eventId, long organizerId) {
        Event event = getEventById(eventId);
        if (!event.getOrganizerId().equals(organizerId)) {
            throw new AuthorizationException("You do not have permission to manage this event.");
        }
        return event;
    }

    public List<Event> getOrganizerEvents(long organizerId) {
        return eventDao.findByOrganizer(organizerId);
    }

    public List<Event> getEventsForAdmin(EventStatus statusFilter, String query) {
        return eventDao.findAllForAdmin(statusFilter, query);
    }

    public List<TicketType> getTicketTypesForEvent(long eventId) {
        return ticketTypeDao.findByEventId(eventId);
    }

    public Event saveEvent(
            User organizer,
            Long eventId,
            String title,
            String category,
            String description,
            LocalDate eventDate,
            LocalTime startTime,
            LocalTime endTime,
            LocalDateTime registrationDeadline,
            String venue,
            String city,
            int capacity,
            boolean submitImmediately) {
        String cleanTitle = ValidationUtil.requireNonBlank(title, "Event title", 160);
        String cleanCategory = ValidationUtil.requireNonBlank(category, "Category", 60);
        String cleanDesc = ValidationUtil.requireNonBlank(description, "Description", 4000);
        String cleanVenue = ValidationUtil.requireNonBlank(venue, "Venue", 200);
        String cleanCity = ValidationUtil.requireNonBlank(city, "City", 100);

        if (capacity < 1 || capacity > 100000) {
            throw new ValidationException("Event capacity must be between 1 and 100,000.");
        }
        if (eventDate.isBefore(LocalDate.now())) {
            throw new ValidationException("Event date cannot be in the past.");
        }
        if (endTime != null && !endTime.isAfter(startTime)) {
            throw new ValidationException("End time must be after start time.");
        }
        LocalDateTime eventStart = LocalDateTime.of(eventDate, startTime);
        if (registrationDeadline.isAfter(eventStart)) {
            throw new ValidationException("Registration deadline must be on or before the event start time.");
        }

        if (eventId == null) {
            Event e = new Event();
            e.setOrganizerId(organizer.getId());
            e.setTitle(cleanTitle);
            e.setCategory(cleanCategory);
            e.setDescription(cleanDesc);
            e.setEventDate(eventDate);
            e.setStartTime(startTime);
            e.setEndTime(endTime);
            e.setRegistrationDeadline(registrationDeadline);
            e.setVenue(cleanVenue);
            e.setCity(cleanCity);
            e.setCapacity(capacity);
            e.setStatus(submitImmediately ? EventStatus.PENDING_APPROVAL : EventStatus.DRAFT);

            Event created = eventDao.create(e);
            logActivity(organizer, submitImmediately ? ActivityType.EVENT_SUBMITTED : ActivityType.EVENT_CREATED,
                    created.getId(),
                    (submitImmediately ? "Created and submitted \"" : "Created draft event \"") + cleanTitle + "\".");
            return created;
        }

        Event existing = getOwnedEvent(eventId, organizer.getId());
        if (existing.getStatus() == EventStatus.CANCELLED) {
            throw new BusinessRuleException("Cancelled events cannot be edited.");
        }
        existing.setTitle(cleanTitle);
        existing.setCategory(cleanCategory);
        existing.setDescription(cleanDesc);
        existing.setEventDate(eventDate);
        existing.setStartTime(startTime);
        existing.setEndTime(endTime);
        existing.setRegistrationDeadline(registrationDeadline);
        existing.setVenue(cleanVenue);
        existing.setCity(cleanCity);
        existing.setCapacity(capacity);

        if (submitImmediately) {
            if (existing.getStatus() == EventStatus.DRAFT || existing.getStatus() == EventStatus.REJECTED) {
                existing.setStatus(EventStatus.PENDING_APPROVAL);
            }
        }
        eventDao.update(existing);
        logActivity(organizer, submitImmediately ? ActivityType.EVENT_SUBMITTED : ActivityType.EVENT_UPDATED,
                existing.getId(), "Updated event \"" + cleanTitle + "\" (status=" + existing.getStatus().name() + ").");
        return existing;
    }

    public void submitForApproval(User organizer, long eventId) {
        Event event = getOwnedEvent(eventId, organizer.getId());
        if (!event.getStatus().canSubmitForApproval()) {
            throw new BusinessRuleException("Only draft or rejected events can be submitted for approval.");
        }
        if (ticketTypeDao.findByEventId(eventId).isEmpty()) {
            throw new BusinessRuleException("Please add at least one ticket tier before submitting for approval.");
        }
        eventDao.updateStatusAndReview(eventId, EventStatus.PENDING_APPROVAL, null, null);
        logActivity(organizer, ActivityType.EVENT_SUBMITTED, eventId,
                "Submitted event \"" + event.getTitle() + "\" for administrator approval.");
    }

    public void cancelEventByOrganizer(User organizer, long eventId) {
        Event event = getOwnedEvent(eventId, organizer.getId());
        if (event.getStatus() == EventStatus.CANCELLED) {
            throw new BusinessRuleException("Event is already cancelled.");
        }
        eventDao.updateStatusAndReview(eventId, EventStatus.CANCELLED, null, "Cancelled by organizer");
        logActivity(organizer, ActivityType.EVENT_CANCELLED, eventId,
                "Organizer cancelled event \"" + event.getTitle() + "\".");

        for (Long attendeeId : registrationDao.findConfirmedAttendeeIdsByEvent(eventId)) {
            Notification n = new Notification();
            n.setUserId(attendeeId);
            n.setEventId(eventId);
            n.setSenderId(organizer.getId());
            n.setCategory(NotificationCategory.SYSTEM);
            n.setTitle("Event Cancelled: " + event.getTitle());
            n.setMessage("The organizer has cancelled \"" + event.getTitle() + "\". Check My Tickets for status details.");
            notificationDao.create(n);
        }
    }

    public void reviewEventByAdmin(User admin, long eventId, boolean approve, String decisionNote) {
        Event event = getEventById(eventId);
        if (event.getStatus() == EventStatus.CANCELLED) {
            throw new BusinessRuleException("Cancelled events cannot be approved or rejected.");
        }
        String note = ValidationUtil.optionalTrimmed(decisionNote, 500, "Decision note");
        if (!approve && (note == null || note.isBlank())) {
            throw new ValidationException("Please provide a reason when rejecting an event.");
        }

        EventStatus nextStatus = approve ? EventStatus.APPROVED : EventStatus.REJECTED;
        eventDao.updateStatusAndReview(eventId, nextStatus, admin.getId(), note);

        Notification n = new Notification();
        n.setUserId(event.getOrganizerId());
        n.setEventId(eventId);
        n.setSenderId(admin.getId());
        n.setCategory(NotificationCategory.APPROVAL);
        n.setTitle((approve ? "Event Approved: " : "Event Rejected: ") + event.getTitle());
        n.setMessage(note != null ? note
                : (approve ? "Your event has been approved and is now visible to attendees."
                           : "Your event was not approved."));
        notificationDao.create(n);

        logActivity(admin, approve ? ActivityType.EVENT_APPROVED : ActivityType.EVENT_REJECTED, eventId,
                (approve ? "Approved" : "Rejected") + " event \"" + event.getTitle() + "\".");
    }

    public TicketType saveTicketType(
            User organizer,
            long eventId,
            Long ticketTypeId,
            String name,
            String description,
            BigDecimal price,
            int totalQuantity,
            int maxPerOrder,
            LocalDateTime salesEndAt) {
        Event event = getOwnedEvent(eventId, organizer.getId());
        String cleanName = ValidationUtil.requireNonBlank(name, "Ticket tier name", 80);
        String cleanDesc = ValidationUtil.optionalTrimmed(description, 255, "Ticket description");

        if (price.compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidationException("Ticket price cannot be negative.");
        }
        if (totalQuantity < 1 || totalQuantity > 100000) {
            throw new ValidationException("Total ticket quantity must be between 1 and 100,000.");
        }
        if (maxPerOrder < 1 || maxPerOrder > 20) {
            throw new ValidationException("Max per order must be between 1 and 20.");
        }

        if (ticketTypeId == null) {
            TicketType t = new TicketType();
            t.setEventId(eventId);
            t.setName(cleanName);
            t.setDescription(cleanDesc);
            t.setPrice(price);
            t.setTotalQuantity(totalQuantity);
            t.setAvailableQuantity(totalQuantity);
            t.setMaxPerOrder(maxPerOrder);
            t.setSalesEndAt(salesEndAt != null ? salesEndAt : event.getRegistrationDeadline());
            TicketType created = ticketTypeDao.create(t);
            logActivity(organizer, ActivityType.TICKET_TYPE_SAVED, created.getId(),
                    "Added ticket tier \"" + cleanName + "\" for \"" + event.getTitle() + "\".");
            return created;
        }

        TicketType existing = ticketTypeDao.findById(ticketTypeId)
                .orElseThrow(() -> new ResourceNotFoundException("Ticket tier not found."));
        if (!existing.getEventId().equals(eventId)) {
            throw new AuthorizationException("Ticket tier does not belong to this event.");
        }
        int alreadySold = existing.getSoldQuantity();
        if (totalQuantity < alreadySold) {
            throw new BusinessRuleException("Total quantity cannot be less than already sold tickets (" + alreadySold + ").");
        }
        existing.setName(cleanName);
        existing.setDescription(cleanDesc);
        existing.setPrice(price);
        existing.setTotalQuantity(totalQuantity);
        existing.setAvailableQuantity(totalQuantity - alreadySold);
        existing.setMaxPerOrder(maxPerOrder);
        existing.setSalesEndAt(salesEndAt);
        ticketTypeDao.update(existing);

        logActivity(organizer, ActivityType.TICKET_TYPE_SAVED, existing.getId(),
                "Updated ticket tier \"" + cleanName + "\" for \"" + event.getTitle() + "\".");
        return existing;
    }

    public void deleteUnusedTicketType(User organizer, long eventId, long ticketTypeId) {
        getOwnedEvent(eventId, organizer.getId());
        if (!ticketTypeDao.deleteIfUnused(ticketTypeId, eventId)) {
            throw new BusinessRuleException("Cannot delete a ticket tier that already has purchases.");
        }
    }

    public int sendAnnouncementToAttendees(User organizer, long eventId, String title, String message) {
        Event event = getOwnedEvent(eventId, organizer.getId());
        String cleanTitle = ValidationUtil.requireNonBlank(title, "Announcement subject", 160);
        String cleanMessage = ValidationUtil.requireNonBlank(message, "Announcement message", 2000);

        List<Long> attendeeIds = registrationDao.findConfirmedAttendeeIdsByEvent(eventId);
        if (attendeeIds.isEmpty()) {
            throw new BusinessRuleException("There are no confirmed attendees registered for this event yet.");
        }

        for (Long attendeeId : attendeeIds) {
            Notification n = new Notification();
            n.setUserId(attendeeId);
            n.setEventId(eventId);
            n.setSenderId(organizer.getId());
            n.setCategory(NotificationCategory.ANNOUNCEMENT);
            n.setTitle(cleanTitle);
            n.setMessage(cleanMessage);
            notificationDao.create(n);
        }

        logActivity(organizer, ActivityType.ANNOUNCEMENT_SENT, eventId,
                "Sent announcement \"" + cleanTitle + "\" to " + attendeeIds.size()
                        + " attendee(s) of \"" + event.getTitle() + "\".");
        return attendeeIds.size();
    }

    public OrganizerEventStats getOrganizerEventStats(User organizer, long eventId) {
        getOwnedEvent(eventId, organizer.getId());
        return purchaseDao.loadOrganizerEventStats(eventId);
    }

    public List<Registration> getRegistrationsForEvent(User organizer, long eventId) {
        getOwnedEvent(eventId, organizer.getId());
        return registrationDao.findByEventId(eventId);
    }

    public List<WaitlistEntry> getWaitlistForEvent(User organizer, long eventId) {
        getOwnedEvent(eventId, organizer.getId());
        return waitlistDao.findByEventId(eventId);
    }

    private void logActivity(User actor, ActivityType type, Long entityId, String summary) {
        SystemActivity activity = new SystemActivity();
        activity.setActorId(actor.getId());
        activity.setActorName(actor.getFullName());
        activity.setActorRole(actor.getRole().name());
        activity.setActivityType(type.name());
        activity.setEntityType("EVENT");
        activity.setEntityId(entityId);
        activity.setSummary(summary);
        activityDao.record(activity);
    }
}
