package com.eventmanager.model;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Aggregate analytics for an organizer's event, using privacy-conscious demographic buckets.
 */
public class OrganizerEventStats {
    private int confirmedRegistrations;
    private int cancelledRegistrations;
    private int totalTicketsSold;
    private int totalCapacity;
    private int waitingCount;
    private BigDecimal totalDemoRevenue = BigDecimal.ZERO;
    private Map<String, Integer> salesByTicketType = new LinkedHashMap<>();
    private Map<String, Integer> cityDistribution = new LinkedHashMap<>();
    private Map<String, Integer> ageBandDistribution = new LinkedHashMap<>();

    public int getConfirmedRegistrations() {
        return confirmedRegistrations;
    }

    public void setConfirmedRegistrations(int confirmedRegistrations) {
        this.confirmedRegistrations = confirmedRegistrations;
    }

    public int getCancelledRegistrations() {
        return cancelledRegistrations;
    }

    public void setCancelledRegistrations(int cancelledRegistrations) {
        this.cancelledRegistrations = cancelledRegistrations;
    }

    public int getTotalTicketsSold() {
        return totalTicketsSold;
    }

    public void setTotalTicketsSold(int totalTicketsSold) {
        this.totalTicketsSold = totalTicketsSold;
    }

    public int getTotalCapacity() {
        return totalCapacity;
    }

    public void setTotalCapacity(int totalCapacity) {
        this.totalCapacity = totalCapacity;
    }

    public int getWaitingCount() {
        return waitingCount;
    }

    public void setWaitingCount(int waitingCount) {
        this.waitingCount = waitingCount;
    }

    public BigDecimal getTotalDemoRevenue() {
        return totalDemoRevenue;
    }

    public void setTotalDemoRevenue(BigDecimal totalDemoRevenue) {
        this.totalDemoRevenue = totalDemoRevenue;
    }

    public Map<String, Integer> getSalesByTicketType() {
        return salesByTicketType;
    }

    public void setSalesByTicketType(Map<String, Integer> salesByTicketType) {
        this.salesByTicketType = salesByTicketType;
    }

    public Map<String, Integer> getCityDistribution() {
        return cityDistribution;
    }

    public void setCityDistribution(Map<String, Integer> cityDistribution) {
        this.cityDistribution = cityDistribution;
    }

    public Map<String, Integer> getAgeBandDistribution() {
        return ageBandDistribution;
    }

    public void setAgeBandDistribution(Map<String, Integer> ageBandDistribution) {
        this.ageBandDistribution = ageBandDistribution;
    }
}
