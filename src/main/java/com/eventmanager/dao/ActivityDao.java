package com.eventmanager.dao;

import com.eventmanager.model.SystemActivity;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public interface ActivityDao {
    void record(SystemActivity activity);
    void record(Connection conn, SystemActivity activity) throws SQLException;
    List<SystemActivity> findRecent(int limit);
}
