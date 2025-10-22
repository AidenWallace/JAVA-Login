package com.studentenrolment.util;

import java.sql.*;

public class VerifyDatabase {
    public static void main(String[] args) {
        System.out.println("=== DATABASE VERIFICATION ===");
        
        try (Connection conn = DBConnection.getConnection()) {
            System.out.println("✓ Connected to database successfully");
            
            // Check if users table has admin
            System.out.println("\n--- Checking USERS table ---");
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT * FROM users")) {
                
                boolean hasAdmin = false;
                int userCount = 0;
                while (rs.next()) {
                    userCount++;
                    String username = rs.getString("username");
                    String password = rs.getString("password");
                    String role = rs.getString("role");
                    System.out.println("User " + userCount + ": " + username + " | " + password + " | " + role);
                    
                    if ("admin".equals(username)) {
                        hasAdmin = true;
                        System.out.println("✓ ADMIN USER FOUND!");
                    }
                }
                
                if (!hasAdmin) {
                    System.out.println("❌ ADMIN USER NOT FOUND! Creating now...");
                    // Create admin user
                    try (Statement insertStmt = conn.createStatement()) {
                        int rows = insertStmt.executeUpdate(
                            "INSERT INTO users (username, password, role) VALUES ('admin', 'admin123', 'admin')"
                        );
                        System.out.println("✓ Admin user created! Rows affected: " + rows);
                    }
                }
                
                if (userCount == 0) {
                    System.out.println("❌ NO USERS IN DATABASE!");
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Database verification failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}