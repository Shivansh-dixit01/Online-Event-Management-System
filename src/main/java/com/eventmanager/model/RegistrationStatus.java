package com.eventmanager.model;

public enum RegistrationStatus {
    CONFIRMED("Confirmed", "success"),
    CANCELLED("Cancelled", "secondary"),
    WAITLISTED("Waitlisted", "info");

    private final String label;
    private final String badgeClass;

    RegistrationStatus(String label, String badgeClass) {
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
