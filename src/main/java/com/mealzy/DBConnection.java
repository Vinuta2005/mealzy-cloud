package com.mealzy;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL = required("MEALZY_DB_URL");
    private static final String USERNAME = required("MEALZY_DB_USER");
    private static final String PASSWORD = required("MEALZY_DB_PASSWORD");
    private static String required(String key) {
        String val = System.getenv(key);
        if (val==null || val.isBlank()) throw new IllegalStateException("Missing "+key);
        return val;
    }

    public static boolean isolatedDemo() {
        return false;
    }

    public static Connection getConnection() {

        Connection connection = null;

        try {
            // Load MySQL JDBC Driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            connection = DriverManager.getConnection(
                    URL, USERNAME, PASSWORD);

        } catch (ClassNotFoundException e) {
            System.out.println("MySQL JDBC Driver not found!");
            e.printStackTrace();

        } catch (SQLException e) {
            System.out.println("Database connection failed!");
            e.printStackTrace();
        }

        return connection;
    }
}
