package com.eventmanager.model;

/**
 * Common contract for domain entities persisted with a surrogate primary key.
 */
public interface Identifiable {
    Long getId();
    void setId(Long id);
}
