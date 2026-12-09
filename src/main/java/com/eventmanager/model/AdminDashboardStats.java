package com.eventmanager.model;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

public class AdminDashboardStats {
    private int totalUsers;
    private int activeUsers;
    private int totalEvents;
    private int pendingApprovals;
    private int approvedEvents;
    private int totalRegistrations;
    private int totalTicketsSold;
    private BigDecimal totalDemoRevenue = BigDecimal.ZERO;
    private int activeWaitlistCount;
    private Map<String, Integer> eventsByStatus = new LinkedHashMap<>();
    private Map<String, Integer> ticketsSoldByEvent = new LinkedHashMap<>();

    public int getTotalUsers() {
        return totalUsers;
    }

    public void setTotalUsers(int totalUsers) {
        this.totalUsers = totalUsers;
    }

    public int getActiveUsers() {
        return activeUsers;
    }

    public void setActiveUsers(int activeUsers) {
        this.activeUsers = activeUsers;
    }

    public int getTotalEvents() {
        return totalEvents;
    }

    public void setTotalEvents(int totalEvents) {
        this.totalEvents = totalEvents;
    }

    public int getPendingApprovals() {
        return pendingApprovals;
    }

    public void setPendingApprovals(int pendingApprovals) {
        this.pendingApprovals = pendingApprovals;
    }

    public int getApprovedEvents() {
        return approvedEvents;
    }

    public void setApprovedEvents(int approvedEvents) {
        this.approvedEvents = approvedEvents;
    }

    public int getTotalRegistrations() {
        return totalRegistrations;
    }

    public void setTotalRegistrations(int totalRegistrations) {
        this.totalRegistrations = totalRegistrations;
    }

    public int getTotalTicketsSold() {
        return totalTicketsSold;
    }

    public void setTotalTicketsSold(int totalTicketsSold) {
        this.totalTicketsSold = totalTicketsSold;
    }

    public BigDecimal getTotalDemoRevenue() {
        return totalDemoRevenue;
    }

    public void setTotalDemoRevenue(BigDecimal totalDemoRevenue) {
        this.totalDemoRevenue = totalDemoRevenue;
    }

    public int getActiveWaitlistCount() {
        return activeWaitlistCount;
    }

    public void setActiveWaitlistCount(int activeWaitlistCount) {
        this.activeWaitlistCount = activeWaitlistCount;
    }

    public Map<String, Integer> getEventsByStatus() {
        return eventsByStatus;
    }

    public void setEventsByStatus(Map<String, Integer> eventsByStatus) {
        this.eventsByStatus = eventsByStatus;
    }

    public Map<String, Integer> getTicketsSoldByEvent() {
        return ticketsSoldByEvent;
    }

    public void setTicketsSoldByEvent(Map<String, Integer> ticketsSoldByEvent) {
        this.ticketsSoldByEvent = ticketsSoldByEvent;
    }
}
