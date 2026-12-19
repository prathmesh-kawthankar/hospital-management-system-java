package com.hospital.db;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnection {

    private static final String CONFIG_FILE = "db.properties";
    private static final String DRIVER_CLASS = "com.mysql.cj.jdbc.Driver";

    private DBConnection() {
        // Utility class: prevent instantiation
    }

    public static Connection getConnection() throws SQLException {
        Properties properties = loadProperties();

        String host = properties.getProperty("db.host", "localhost").trim();
        String port = properties.getProperty("db.port", "3306").trim();
        String databaseName = properties.getProperty("db.name", "hospital_management_system").trim();
        String username = properties.getProperty("db.username");
        String password = properties.getProperty("db.password");

        if (username == null || username.trim().isEmpty()) {
            throw new SQLException("Missing 'db.username' in " + CONFIG_FILE + ".");
        }
        if (password == null) {
            throw new SQLException("Missing 'db.password' in " + CONFIG_FILE + ".");
        }

        try {
            Class.forName(DRIVER_CLASS);
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                "MySQL JDBC driver not found. Ensure lib/mysql-connector-j.jar is on the classpath.",
                e
            );
        }

        String url = String.format(
            "jdbc:mysql://%s:%s/%s?allowPublicKeyRetrieval=true&serverTimezone=UTC",
            host,
            port,
            databaseName
        );

        return DriverManager.getConnection(url, username.trim(), password);
    }

    private static Properties loadProperties() throws SQLException {
        Properties properties = new Properties();

        try (FileInputStream input = new FileInputStream(CONFIG_FILE)) {
            properties.load(input);
        } catch (FileNotFoundException e) {
            throw new SQLException(
                "Configuration file '" + CONFIG_FILE + "' not found. "
                    + "Copy db.properties.example to db.properties and set your MySQL credentials.",
                e
            );
        } catch (IOException e) {
            throw new SQLException("Failed to read configuration file '" + CONFIG_FILE + "'.", e);
        }

        return properties;
    }

    // Simple connection test for Milestone 3 (M3)
    public static void main(String[] args) {
        System.out.println("Testing JDBC connection to MySQL...");

        try (Connection connection = getConnection()) {
            if (connection.isValid(5)) {
                DatabaseMetaData metaData = connection.getMetaData();
                System.out.println("Connection successful!");
                System.out.println("Database : " + connection.getCatalog());
                System.out.println("Product  : " + metaData.getDatabaseProductName() + " " + metaData.getDatabaseProductVersion());
                System.out.println("Driver   : " + metaData.getDriverName() + " " + metaData.getDriverVersion());
            } else {
                System.err.println("Connection opened, but failed validation check.");
            }
        } catch (SQLException e) {
            System.err.println("Database connection failed: " + e.getMessage());
            System.err.println("SQLState: " + e.getSQLState() + " | ErrorCode: " + e.getErrorCode());
        }
    }
}
