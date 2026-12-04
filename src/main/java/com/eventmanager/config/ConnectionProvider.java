package com.eventmanager.config;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Abstraction for acquiring JDBC connections to the relational database.
 */
public interface ConnectionProvider {
    Connection getConnection() throws SQLException;
}
