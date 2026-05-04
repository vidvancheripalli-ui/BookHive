package com.bookhive.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    // Make sure to update these credentials based on your MySQL setup
    private static final String URL = "jdbc:mysql://localhost:3307/bookhive";
    private static final String USER = "root";
    private static final String PASSWORD = ""; // default for XAMPP

    public static Connection getConnection() {
        Connection conn = null;
        try {
            // Load the MySQL JDBC driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
        }
        return conn;
    }
}
