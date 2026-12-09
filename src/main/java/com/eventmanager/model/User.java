package com.eventmanager.model;

import java.time.LocalDateTime;

public class User implements Identifiable {
    private Long id;
    private String fullName;
    private String email;
    private String passwordHash;
    private Role role;
    private UserStatus status;
    private String city;
    private AgeBand ageBand = AgeBand.NOT_PROVIDED;
    private boolean notificationsOptIn = true;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Override
    public Long getId() {
        return id;
    }

    @Override
    public void setId(Long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public UserStatus getStatus() {
        return status;
    }

    public void setStatus(UserStatus status) {
        this.status = status;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public AgeBand getAgeBand() {
        return ageBand == null ? AgeBand.NOT_PROVIDED : ageBand;
    }

    public void setAgeBand(AgeBand ageBand) {
        this.ageBand = ageBand == null ? AgeBand.NOT_PROVIDED : ageBand;
    }

    public boolean isNotificationsOptIn() {
        return notificationsOptIn;
    }

    public void setNotificationsOptIn(boolean notificationsOptIn) {
        this.notificationsOptIn = notificationsOptIn;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public boolean isActive() {
        return status == UserStatus.ACTIVE;
    }

    public String getFormattedCreatedAt() {
        return com.eventmanager.util.DateTimeUtil.formatDateTime(createdAt);
    }
}
