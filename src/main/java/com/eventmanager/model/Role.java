package com.eventmanager.model;

/**
 * Application authorization roles with default dashboard routes.
 */
public enum Role {
    ADMIN("Administrator", "/admin/dashboard"),
    ORGANIZER("Event Organizer", "/organizer/dashboard"),
    ATTENDEE("Attendee", "/attendee/dashboard");

    private final String displayName;
    private final String dashboardPath;

    Role(String displayName, String dashboardPath) {
        this.displayName = displayName;
        this.dashboardPath = dashboardPath;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDashboardPath() {
        return dashboardPath;
    }
}
