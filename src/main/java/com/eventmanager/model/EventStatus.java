package com.eventmanager.model;

public enum EventStatus {
    DRAFT("Draft", "secondary"),
    PENDING_APPROVAL("Pending Approval", "warning"),
    APPROVED("Approved", "success"),
    REJECTED("Rejected", "danger"),
    CANCELLED("Cancelled", "dark");

    private final String label;
    private final String badgeClass;

    EventStatus(String label, String badgeClass) {
        this.label = label;
        this.badgeClass = badgeClass;
    }

    public String getLabel() {
        return label;
    }

    public String getBadgeClass() {
        return badgeClass;
    }

    public boolean isPubliclyVisible() {
        return this == APPROVED;
    }

    public boolean canSubmitForApproval() {
        return this == DRAFT || this == REJECTED;
    }
}
