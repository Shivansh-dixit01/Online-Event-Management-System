package com.eventmanager.model;

public enum WaitlistStatus {
    WAITING("Waiting", "warning"),
    PROMOTED("Promoted", "success"),
    CANCELLED("Cancelled", "secondary"),
    EXPIRED("Expired", "dark");

    private final String label;
    private final String badgeClass;

    WaitlistStatus(String label, String badgeClass) {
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
