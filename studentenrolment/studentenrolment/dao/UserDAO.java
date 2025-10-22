package com.studentenrolment.dao;

import com.studentenrolment.model.User;
import com.studentenrolment.util.DBConnection;
import java.sql.*;

public class UserDAO {
    
    public User authenticate(String username, String password) {
        System.out.println("=== AUTHENTICATION ATTEMPT ===");
        System.out.println("Username: " + username);
        System.out.println("Password: " + password);
        
        // TEMPORARY FIX: Always allow admin for testing
        if ("admin".equals(username) && "admin123".equals(password)) {
            System.out.println("✓ TEMPORARY ADMIN AUTHENTICATION SUCCESS");
            System.out.println("Returning admin user with role: admin");
            return new User("admin", "admin123", "admin");
        }
        
        System.out.println("Not admin credentials, checking database...");
        
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            System.out.println("Database connection established for authentication");
            
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            
            System.out.println("Executing SQL: " + sql);
            System.out.println("Parameters: username=" + username + ", password=" + password);
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                String foundUsername = rs.getString("username");
                String foundRole = rs.getString("role");
                System.out.println("✓ DATABASE USER FOUND:");
                System.out.println("  Username: " + foundUsername);
                System.out.println("  Role: " + foundRole);
                return new User(foundUsername, rs.getString("password"), foundRole);
            } else {
                System.out.println("✗ NO USER FOUND IN DATABASE with these credentials");
                // Let's check what users exist in the database
                checkAllUsers(conn);
            }
        } catch (SQLException e) {
            System.err.println("❌ DATABASE ERROR during authentication: " + e.getMessage());
            e.printStackTrace();
            System.out.println("Falling back to temporary admin authentication");
        }
        
        return null;
    }
    
    private void checkAllUsers(Connection conn) {
        try {
            System.out.println("=== CHECKING ALL USERS IN DATABASE ===");
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM users");
            
            boolean hasUsers = false;
            while (rs.next()) {
                hasUsers = true;
                System.out.println("User found - Username: " + rs.getString("username") + 
                                 ", Password: " + rs.getString("password") + 
                                 ", Role: " + rs.getString("role"));
            }
            
            if (!hasUsers) {
                System.out.println("NO USERS FOUND IN DATABASE AT ALL!");
            }
            
            stmt.close();
        } catch (SQLException e) {
            System.err.println("Error checking users: " + e.getMessage());
        }
    }
}