package com.eventmanager.model;

import java.math.BigDecimal;

/**
 * Summary row for admin reporting tables (registrations and ticket revenue per event).
 */
public class EventSalesSummary {
    private Long eventId;
    private String eventTitle;
    private String organizerName;
    private EventStatus status;
    private int confirmedRegistrations;
    private int ticketsSold;
    private BigDecimal demoRevenue = BigDecimal.ZERO;

    public Long getEventId() {
        return eventId;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public String getEventTitle() {
        return eventTitle;
    }

    public void setEventTitle(String eventTitle) {
        this.eventTitle = eventTitle;
    }

    public String getOrganizerName() {
        return organizerName;
    }

    public void setOrganizerName(String organizerName) {
        this.organizerName = organizerName;
    }

    public EventStatus getStatus() {
        return status;
    }

    public void setStatus(EventStatus status) {
        this.status = status;
    }

    public int getConfirmedRegistrations() {
        return confirmedRegistrations;
    }

    public void setConfirmedRegistrations(int confirmedRegistrations) {
        this.confirmedRegistrations = confirmedRegistrations;
    }

    public int getTicketsSold() {
        return ticketsSold;
    }

    public void setTicketsSold(int ticketsSold) {
        this.ticketsSold = ticketsSold;
    }

    public BigDecimal getDemoRevenue() {
        return demoRevenue;
    }

    public void setDemoRevenue(BigDecimal demoRevenue) {
        this.demoRevenue = demoRevenue;
    }
}
