package com.eventmanager.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * MySQL 8 JDBC implementation of {@link ConnectionProvider}.
 */
public class MySqlConnectionProvider implements ConnectionProvider {
    private final String url;
    private final String user;
    private final String password;

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ex) {
            throw new IllegalStateException("MySQL JDBC driver not found on classpath", ex);
        }
    }

    public MySqlConnectionProvider() {
        this(AppConfig.getInstance());
    }

    public MySqlConnectionProvider(AppConfig config) {
        this(config.getDbUrl(), config.getDbUser(), config.getDbPassword());
    }

    public MySqlConnectionProvider(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    @Override
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}
