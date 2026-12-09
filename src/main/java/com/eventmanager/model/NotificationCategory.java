package com.eventmanager.model;

public enum NotificationCategory {
    ANNOUNCEMENT("Announcement", "primary"),
    REGISTRATION("Registration", "success"),
    PURCHASE("Ticket Purchase", "success"),
    WAITLIST("Waitlist", "warning"),
    APPROVAL("Event Approval", "info"),
    SYSTEM("System", "secondary");

    private final String label;
    private final String badgeClass;

    NotificationCategory(String label, String badgeClass) {
        this.label = label;
        this.badgeClass = badgeClass;
    }

    public String getLabel() {
        return label;
    }

    public String getBadgeClass() {
        return badgeClass;
    }
}
