package com.eventmanager.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class Event implements Identifiable {
    private Long id;
    private Long organizerId;
    private String organizerName;
    private String title;
    private String category;
    private String description;
    private LocalDate eventDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private LocalDateTime registrationDeadline;
    private String venue;
    private String city;
    private int capacity;
    private EventStatus status = EventStatus.DRAFT;
    private Long reviewedBy;
    private String reviewerName;
    private String reviewDecisionNote;
    private LocalDateTime reviewedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Aggregated summary fields populated by browse/dashboard queries
    private BigDecimal minTicketPrice;
    private int totalTicketsAvailable;
    private int totalTicketsSold;

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public void setId(Long id) {
        this.id = id;
    }

    public Long getOrganizerId() {
        return organizerId;
    }

    public void setOrganizerId(Long organizerId) {
        this.organizerId = organizerId;
    }

    public String getOrganizerName() {
        return organizerName;
    }

    public void setOrganizerName(String organizerName) {
        this.organizerName = organizerName;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getEventDate() {
        return eventDate;
    }

    public void setEventDate(LocalDate eventDate) {
        this.eventDate = eventDate;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public LocalDateTime getRegistrationDeadline() {
        return registrationDeadline;
    }

    public void setRegistrationDeadline(LocalDateTime registrationDeadline) {
        this.registrationDeadline = registrationDeadline;
    }

    public String getVenue() {
        return venue;
    }

    public void setVenue(String venue) {
        this.venue = venue;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public EventStatus getStatus() {
        return status;
    }

    public void setStatus(EventStatus status) {
        this.status = status;
    }

    public Long getReviewedBy() {
        return reviewedBy;
    }

    public void setReviewedBy(Long reviewedBy) {
        this.reviewedBy = reviewedBy;
    }

    public String getReviewerName() {
        return reviewerName;
    }

    public void setReviewerName(String reviewerName) {
        this.reviewerName = reviewerName;
    }

    public String getReviewDecisionNote() {
        return reviewDecisionNote;
    }

    public void setReviewDecisionNote(String reviewDecisionNote) {
        this.reviewDecisionNote = reviewDecisionNote;
    }

    public LocalDateTime getReviewedAt() {
        return reviewedAt;
    }

    public void setReviewedAt(LocalDateTime reviewedAt) {
        this.reviewedAt = reviewedAt;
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

    public BigDecimal getMinTicketPrice() {
        return minTicketPrice;
    }

    public void setMinTicketPrice(BigDecimal minTicketPrice) {
        this.minTicketPrice = minTicketPrice;
    }

    public int getTotalTicketsAvailable() {
        return totalTicketsAvailable;
    }

    public void setTotalTicketsAvailable(int totalTicketsAvailable) {
        this.totalTicketsAvailable = totalTicketsAvailable;
    }

    public int getTotalTicketsSold() {
        return totalTicketsSold;
    }

    public void setTotalTicketsSold(int totalTicketsSold) {
        this.totalTicketsSold = totalTicketsSold;
    }

    public boolean isRegistrationOpen() {
        return status == EventStatus.APPROVED
                && registrationDeadline != null
                && !registrationDeadline.isBefore(LocalDateTime.now())
                && eventDate != null
                && !eventDate.isBefore(LocalDate.now());
    }

    public boolean isUpcoming() {
        return eventDate != null && !eventDate.isBefore(LocalDate.now());
    }

    public String getFormattedEventDate() {
        return com.eventmanager.util.DateTimeUtil.formatDate(eventDate);
    }

    public String getFormattedStartTime() {
        return com.eventmanager.util.DateTimeUtil.formatTime(startTime);
    }

    public String getFormattedEndTime() {
        return com.eventmanager.util.DateTimeUtil.formatTime(endTime);
    }

    public String getFormattedRegistrationDeadline() {
        return com.eventmanager.util.DateTimeUtil.formatDateTime(registrationDeadline);
    }

    public String getRegistrationDeadlineInput() {
        return com.eventmanager.util.DateTimeUtil.formatForHtmlInput(registrationDeadline);
    }

    public String getFormattedReviewedAt() {
        return com.eventmanager.util.DateTimeUtil.formatDateTime(reviewedAt);
    }
}
