package com.skillpilot.reporting;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Creates MySQL connections using environment-based credentials. */
public final class Database {
    private Database() { }

    public static Connection getConnection() throws SQLException {
        String url = envOrDefault(
                "DB_URL",
                "jdbc:mysql://localhost:3306/library_db?useSSL=false&serverTimezone=UTC"
        );
        String username = envOrDefault("DB_USERNAME", "root");
        String password = System.getenv().getOrDefault("DB_PASSWORD", "");

        return DriverManager.getConnection(url, username, password);
    }

    private static String envOrDefault(String key, String defaultValue) {
        String value = System.getenv(key);
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
