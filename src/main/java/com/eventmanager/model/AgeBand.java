package com.eventmanager.model;

/**
 * Privacy-conscious age bands for optional aggregate demographic reporting.
 */
public enum AgeBand {
    NOT_PROVIDED("Not provided"),
    UNDER_18("Under 18"),
    AGE_18_24("18 - 24"),
    AGE_25_34("25 - 34"),
    AGE_35_44("35 - 44"),
    AGE_45_54("45 - 54"),
    AGE_55_PLUS("55+");

    private final String label;

    AgeBand(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
