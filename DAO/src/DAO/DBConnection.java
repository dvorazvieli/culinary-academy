package DAO;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    // שם בסיס הנתונים שהגדרנו בסקריפט
    private static final String URL = env("DB_URL", "jdbc:mysql://localhost:3306/school_system?serverTimezone=UTC");
    private static final String USER = env("DB_USER", "root");
    private static final String PASSWORD = env("DB_PASSWORD", "");

    // Connection details come from environment variables (DB_URL, DB_USER, DB_PASSWORD)
    private static String env(String name, String fallback) {
        String v = System.getenv(name);
        return (v == null || v.isEmpty()) ? fallback : v;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}