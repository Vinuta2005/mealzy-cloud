package com.mealzy;

import java.sql.Connection;

public class DBConnectionTest {

    public static void main(String[] args) {

        Connection connection = DBConnection.getConnection();

        if (connection != null) {
            System.out.println("Mealzy database is ready!");
        } else {
            System.out.println("Unable to connect to Mealzy database.");
        }

    }
}
