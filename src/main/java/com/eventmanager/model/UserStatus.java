package com.eventmanager.model;

public enum UserStatus {
    ACTIVE("Active", "success"),
    INACTIVE("Inactive", "secondary"),
    SUSPENDED("Suspended", "danger");

    private final String label;
    private final String badgeClass;

    UserStatus(String label, String badgeClass) {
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
