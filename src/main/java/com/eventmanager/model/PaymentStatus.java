package com.eventmanager.model;

public enum PaymentStatus {
    DEMO_PAID("Demo Paid", "success"),
    DEMO_REFUNDED("Demo Refunded", "secondary"),
    FAILED("Failed", "danger");

    private final String label;
    private final String badgeClass;

    PaymentStatus(String label, String badgeClass) {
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
