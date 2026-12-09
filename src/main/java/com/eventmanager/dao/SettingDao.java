package com.eventmanager.dao;

import com.eventmanager.model.SystemSetting;

import java.util.List;
import java.util.Optional;

public interface SettingDao {
    List<SystemSetting> findAll();
    Optional<SystemSetting> findByKey(String key);
    void upsert(SystemSetting setting);
}
