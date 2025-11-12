package com.flightapp;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database {
    private static String url = "jdbc:mysql://localhost:3306/flightapp?useSSL=false&serverTimezone=UTC";
    private static String user = "root"; // <-- update before running
    private static String password = "1234"; // <-- update before running

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("✅ MySQL JDBC Driver loaded successfully");
        } catch (ClassNotFoundException e) {
            System.err.println("❌ MySQL JDBC Driver not found. Make sure mysql-connector-java JAR is on classpath.");
            System.err.println("Error: " + e.getMessage());
        }
    }

    public static Connection getConnection() throws SQLException {
        System.out.println("DEBUG: Attempting to connect to: " + url);
        Connection conn = DriverManager.getConnection(url, user, password);
        System.out.println("DEBUG: Connection established successfully");
        return conn;
    }

    public static void setCredentials(String jdbcUrl, String dbUser, String dbPassword) {
        url = jdbcUrl;
        user = dbUser;
        password = dbPassword;
        System.out.println("DEBUG: Database credentials updated - URL: " + url + ", User: " + user);
    }
}
