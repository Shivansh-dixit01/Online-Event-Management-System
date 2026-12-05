package com.eventmanager.service;

import com.eventmanager.dao.ActivityDao;
import com.eventmanager.dao.SettingDao;
import com.eventmanager.exception.ValidationException;
import com.eventmanager.model.ActivityType;
import com.eventmanager.model.SystemActivity;
import com.eventmanager.model.SystemSetting;
import com.eventmanager.model.User;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SettingService {
    private static final String SITE_NAME = "JavaTitans";
    private static final String LEGACY_SITE_NAME = "EventFlow — Online Event Manager";

    private final SettingDao settingDao;
    private final ActivityDao activityDao;

    public SettingService(SettingDao settingDao, ActivityDao activityDao) {
        this.settingDao = settingDao;
        this.activityDao = activityDao;
    }

    public List<SystemSetting> getAllSettings() {
        return settingDao.findAll();
    }

    public Map<String, String> getSettingsMap() {
        Map<String, String> map = new LinkedHashMap<>();
        for (SystemSetting s : settingDao.findAll()) {
            map.put(s.getKey(), "site_name".equals(s.getKey()) ? displaySiteName(s.getValue()) : s.getValue());
        }
        return map;
    }

    public String getSiteName() {
        return displaySiteName(getValue("site_name", SITE_NAME));
    }

    public int getMaxTicketsPerOrder() {
        return parseIntOrDefault(getValue("max_tickets_per_order", "6"), 6, 1, 20);
    }

    public boolean isPublicRegistrationAllowed() {
        return Boolean.parseBoolean(getValue("allow_public_registration", "true"));
    }

    public boolean isAutoPromoteWaitlist() {
        return Boolean.parseBoolean(getValue("auto_promote_waitlist", "true"));
    }

    public int getActivityRefreshSeconds() {
        return parseIntOrDefault(getValue("activity_refresh_seconds", "10"), 10, 5, 120);
    }

    public String getMaintenanceBanner() {
        return getValue("maintenance_banner", "");
    }

    public void updateSettings(User admin, Map<String, String> updates) {
        String siteName = updates.getOrDefault("site_name", SITE_NAME).trim();
        if (siteName.isEmpty() || siteName.length() > 120) {
            throw new ValidationException("Site name must be between 1 and 120 characters.");
        }
        int maxTickets = parseIntStrict(updates.get("max_tickets_per_order"), "Max tickets per order", 1, 20);
        int refreshSec = parseIntStrict(updates.get("activity_refresh_seconds"), "Activity refresh seconds", 5, 120);
        boolean allowReg = "true".equalsIgnoreCase(updates.get("allow_public_registration"));
        boolean autoPromote = "true".equalsIgnoreCase(updates.get("auto_promote_waitlist"));
        String banner = updates.getOrDefault("maintenance_banner", "").trim();
        if (banner.length() > 250) {
            throw new ValidationException("Maintenance banner cannot exceed 250 characters.");
        }

        saveSetting("site_name", siteName, "Platform display title shown in navigation and headers", admin.getId());
        saveSetting("max_tickets_per_order", String.valueOf(maxTickets),
                "Maximum number of tickets an attendee can purchase in a single order", admin.getId());
        saveSetting("allow_public_registration", String.valueOf(allowReg),
                "Allow new attendees to create accounts via public self-registration", admin.getId());
        saveSetting("auto_promote_waitlist", String.valueOf(autoPromote),
                "Automatically promote eligible waitlisted attendees when tickets are cancelled", admin.getId());
        saveSetting("activity_refresh_seconds", String.valueOf(refreshSec),
                "Polling interval in seconds for Admin live system activity view", admin.getId());
        saveSetting("maintenance_banner", banner,
                "Optional banner displayed across the application when non-empty", admin.getId());

        SystemActivity activity = new SystemActivity();
        activity.setActorId(admin.getId());
        activity.setActorName(admin.getFullName());
        activity.setActorRole(admin.getRole().name());
        activity.setActivityType(ActivityType.SETTINGS_UPDATED.name());
        activity.setEntityType("SYSTEM_SETTING");
        activity.setSummary("Updated platform system settings (max/order=" + maxTickets
                + ", autoWaitlist=" + autoPromote + ").");
        activityDao.record(activity);
    }

    private void saveSetting(String key, String value, String desc, Long adminId) {
        SystemSetting s = new SystemSetting(key, value, desc);
        s.setUpdatedBy(adminId);
        settingDao.upsert(s);
    }

    private String getValue(String key, String fallback) {
        return settingDao.findByKey(key).map(SystemSetting::getValue).orElse(fallback);
    }

    private String displaySiteName(String siteName) {
        if (siteName == null) {
            return SITE_NAME;
        }
        String normalized = siteName.replace("ÔÇö", "—");
        return LEGACY_SITE_NAME.equals(normalized) ? SITE_NAME : siteName;
    }

    private int parseIntOrDefault(String raw, int fallback, int min, int max) {
        try {
            int val = Integer.parseInt(raw.trim());
            return (val < min || val > max) ? fallback : val;
        } catch (Exception ex) {
            return fallback;
        }
    }

    private int parseIntStrict(String raw, String field, int min, int max) {
        if (raw == null || raw.isBlank()) {
            throw new ValidationException(field + " is required.");
        }
        try {
            int val = Integer.parseInt(raw.trim());
            if (val < min || val > max) {
                throw new ValidationException(field + " must be between " + min + " and " + max + ".");
            }
            return val;
        } catch (NumberFormatException ex) {
            throw new ValidationException(field + " must be a whole number.");
        }
    }
}
