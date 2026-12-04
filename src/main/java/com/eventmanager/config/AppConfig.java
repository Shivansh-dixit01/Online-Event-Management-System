package com.eventmanager.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

/**
 * Loads runtime database and server configuration from environment variables,
 * an optional local .env file, or config.local.properties without storing secrets in source control.
 */
public final class AppConfig {
    private static final AppConfig INSTANCE = new AppConfig();

    private final String dbUrl;
    private final String dbUser;
    private final String dbPassword;
    private final int appPort;
    private final String contextPath;

    private AppConfig() {
        Map<String, String> dotEnv = loadDotEnv();
        Properties localProps = loadLocalProperties();

        String host = resolve("DB_HOST", "db.host", dotEnv, localProps, "localhost");
        String port = resolve("DB_PORT", "db.port", dotEnv, localProps, "3306");
        String dbName = resolve("DB_NAME", "db.name", dotEnv, localProps, "online_event_manager");
        String defaultUrl = "jdbc:mysql://" + host + ":" + port + "/" + dbName
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

        this.dbUrl = resolve("DB_URL", "db.url", dotEnv, localProps, defaultUrl);
        this.dbUser = resolve("DB_USER", "db.user", dotEnv, localProps, "root");
        this.dbPassword = resolve("DB_PASSWORD", "db.password", dotEnv, localProps, "");
        this.appPort = parseInt(resolve("APP_PORT", "app.port", dotEnv, localProps, "8080"), 8080);
        this.contextPath = resolve("APP_CONTEXT_PATH", "app.contextPath", dotEnv, localProps, "");
    }

    public static AppConfig getInstance() {
        return INSTANCE;
    }

    public String getDbUrl() {
        return dbUrl;
    }

    public String getDbUser() {
        return dbUser;
    }

    public String getDbPassword() {
        return dbPassword;
    }

    public int getAppPort() {
        return appPort;
    }

    public String getContextPath() {
        return contextPath;
    }

    private static String resolve(
            String envKey,
            String propKey,
            Map<String, String> dotEnv,
            Properties localProps,
            String defaultValue) {
        String envVal = System.getenv(envKey);
        if (envVal != null && !envVal.isEmpty()) {
            return envVal;
        }
        String sysProp = System.getProperty(propKey);
        if (sysProp != null && !sysProp.isEmpty()) {
            return sysProp;
        }
        String dotEnvVal = dotEnv.get(envKey);
        if (dotEnvVal != null && !dotEnvVal.isEmpty()) {
            return dotEnvVal;
        }
        String fileProp = localProps.getProperty(propKey);
        if (fileProp != null && !fileProp.isEmpty()) {
            return fileProp;
        }
        return defaultValue;
    }

    private static Map<String, String> loadDotEnv() {
        Map<String, String> map = new HashMap<>();
        Path path = Path.of(".env");
        if (!Files.isRegularFile(path)) {
            return map;
        }
        try {
            List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);
            for (String raw : lines) {
                String line = raw.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                int idx = line.indexOf('=');
                if (idx > 0) {
                    String key = line.substring(0, idx).trim();
                    String value = line.substring(idx + 1).trim();
                    if ((value.startsWith("\"") && value.endsWith("\""))
                            || (value.startsWith("'") && value.endsWith("'"))) {
                        value = value.substring(1, value.length() - 1);
                    }
                    map.put(key, value);
                }
            }
        } catch (IOException ignored) {
            // Fall back to environment or local properties
        }
        return map;
    }

    private static Properties loadLocalProperties() {
        Properties props = new Properties();
        Path localFile = Path.of("config.local.properties");
        if (!Files.isRegularFile(localFile)) {
            return props;
        }
        try (InputStream in = Files.newInputStream(localFile)) {
            props.load(in);
        } catch (IOException ignored) {
            // Ignore unreadable local config
        }
        return props;
    }

    private static int parseInt(String value, int fallback) {
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ex) {
            return fallback;
        }
    }
}
