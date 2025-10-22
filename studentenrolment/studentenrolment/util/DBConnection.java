package com.studentenrolment.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DBConnection {
    private static final String URL = "jdbc:derby:StudentEnrolmentDB;create=true";
    private static Connection connection = null;
    private static boolean initialized = false;
    
    public static Connection getConnection() {
        if (connection == null) {
            try {
                connection = DriverManager.getConnection(URL);
                System.out.println("✅ Database connection established");
                
                // Initialize tables only once
                if (!initialized) {
                    initializeTables();
                    initialized = true;
                }
            } catch (SQLException e) {
                System.err.println("❌ Database connection failed: " + e.getMessage());
            }
        }
        return connection;
    }
    
    private static void initializeTables() {
        System.out.println("🔄 Creating database tables...");
        
        String[] tables = {
            "CREATE TABLE users (username VARCHAR(50) PRIMARY KEY, password VARCHAR(50) NOT NULL, role VARCHAR(20) NOT NULL)",
            "CREATE TABLE students (student_number VARCHAR(20) PRIMARY KEY, name VARCHAR(100) NOT NULL, password VARCHAR(50) NOT NULL)",
            "CREATE TABLE courses (course_code VARCHAR(20) PRIMARY KEY, title VARCHAR(100) NOT NULL, capacity INT NOT NULL)",
            "CREATE TABLE enrolments (student_number VARCHAR(20), course_code VARCHAR(20), PRIMARY KEY (student_number, course_code))"
        };
        
        String[] tableNames = {"users", "students", "courses", "enrolments"};
        
        try (Connection conn = getConnection()) {
            for (int i = 0; i < tables.length; i++) {
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute(tables[i]);
                    System.out.println("✅ " + tableNames[i] + " table created");
                } catch (SQLException e) {
                    if (e.getSQLState().equals("X0Y32")) {
                        System.out.println("✅ " + tableNames[i] + " table already exists");
                    }
                }
            }
            
            // Create admin user
            createAdminUser(conn);
            System.out.println("✅ Database setup completed");
            
        } catch (SQLException e) {
            System.err.println("❌ Table creation error: " + e.getMessage());
        }
    }
    
    private static void createAdminUser(Connection conn) {
        try {
            // Check if admin exists
            var checkStmt = conn.createStatement();
            var rs = checkStmt.executeQuery("SELECT * FROM users WHERE username = 'admin'");
            
            if (!rs.next()) {
                // Create admin user
                var insertStmt = conn.createStatement();
                insertStmt.executeUpdate("INSERT INTO users VALUES ('admin', 'admin123', 'admin')");
                insertStmt.close();
                System.out.println("✅ Admin user created: admin/admin123");
            } else {
                System.out.println("✅ Admin user already exists");
            }
            checkStmt.close();
        } catch (SQLException e) {
            System.err.println("❌ Admin user creation error: " + e.getMessage());
        }
    }
    
    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                connection = null;
                initialized = false;
                System.out.println("✅ Database connection closed");
            } catch (SQLException e) {
                System.err.println("❌ Error closing database: " + e.getMessage());
            }
        }
    }
}