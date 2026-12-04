package com.eventmanager.model;

public enum ActivityType {
    USER_REGISTERED("User Registered"),
    USER_CREATED("User Created"),
    USER_UPDATED("User Updated"),
    USER_STATUS_CHANGED("User Status Changed"),
    EVENT_CREATED("Event Created"),
    EVENT_UPDATED("Event Updated"),
    EVENT_SUBMITTED("Event Submitted"),
    EVENT_APPROVED("Event Approved"),
    EVENT_REJECTED("Event Rejected"),
    EVENT_CANCELLED("Event Cancelled"),
    TICKET_TYPE_SAVED("Ticket Tier Saved"),
    REGISTRATION_CREATED("Registration Created"),
    REGISTRATION_CANCELLED("Registration Cancelled"),
    TICKET_PURCHASED("Ticket Purchased"),
    WAITLIST_JOINED("Waitlist Joined"),
    WAITLIST_LEFT("Waitlist Cancelled"),
    WAITLIST_PROMOTED("Waitlist Promoted"),
    ANNOUNCEMENT_SENT("Announcement Sent"),
    SETTINGS_UPDATED("Settings Updated");

    private final String label;

    ActivityType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
