package com.eventmanager.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TicketType implements Identifiable {
    private Long id;
    private Long eventId;
    private String name;
    private String description;
    private BigDecimal price = BigDecimal.ZERO;
    private int totalQuantity;
    private int availableQuantity;
    private int maxPerOrder = 5;
    private LocalDateTime salesEndAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public void setId(Long id) {
        this.id = id;
    }

    public Long getEventId() {
        return eventId;
    }

    public void setEventId(Long eventId) {
        this.eventId = eventId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public int getTotalQuantity() {
        return totalQuantity;
    }

    public void setTotalQuantity(int totalQuantity) {
        this.totalQuantity = totalQuantity;
    }

    public int getAvailableQuantity() {
        return availableQuantity;
    }

    public void setAvailableQuantity(int availableQuantity) {
        this.availableQuantity = availableQuantity;
    }

    public int getMaxPerOrder() {
        return maxPerOrder;
    }

    public void setMaxPerOrder(int maxPerOrder) {
        this.maxPerOrder = maxPerOrder;
    }

    public LocalDateTime getSalesEndAt() {
        return salesEndAt;
    }

    public void setSalesEndAt(LocalDateTime salesEndAt) {
        this.salesEndAt = salesEndAt;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public int getSoldQuantity() {
        return Math.max(0, totalQuantity - availableQuantity);
    }

    public boolean isSoldOut() {
        return availableQuantity <= 0;
    }

    public boolean isFree() {
        return price == null || price.compareTo(BigDecimal.ZERO) == 0;
    }

    public boolean isSalesOpen() {
        return salesEndAt == null || !salesEndAt.isBefore(LocalDateTime.now());
    }

    public String getFormattedSalesEndAt() {
        return com.eventmanager.util.DateTimeUtil.formatDateTime(salesEndAt);
    }

    public String getSalesEndAtInput() {
        return com.eventmanager.util.DateTimeUtil.formatForHtmlInput(salesEndAt);
    }
}
