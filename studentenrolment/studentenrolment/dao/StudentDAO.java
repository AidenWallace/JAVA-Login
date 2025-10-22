package com.studentenrolment.dao;

import com.studentenrolment.model.Student;
import com.studentenrolment.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {
    
    public boolean addStudent(Student student) {
        String sql = "INSERT INTO students (student_number, name, password) VALUES (?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, student.getStudentNumber());
            pstmt.setString(2, student.getName());
            pstmt.setString(3, student.getPassword());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error adding student: " + e.getMessage());
            return false;
        }
    }
    
    public Student getStudent(String studentNumber) {
        String sql = "SELECT * FROM students WHERE student_number = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, studentNumber);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return new Student(
                    rs.getString("student_number"),
                    rs.getString("name"),
                    rs.getString("password")
                );
            }
        } catch (SQLException e) {
            System.err.println("Error getting student: " + e.getMessage());
        }
        return null;
    }
    
    public List<Student> getAllStudents() {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM students";
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                students.add(new Student(
                    rs.getString("student_number"),
                    rs.getString("name"),
                    rs.getString("password")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error getting all students: " + e.getMessage());
        }
        return students;
    }
    
    public Student authenticateStudent(String studentNumber, String password) {
    System.out.println("=== STUDENT AUTHENTICATION ATTEMPT ===");
    System.out.println("Student Number: " + studentNumber);
    
    String sql = "SELECT * FROM students WHERE student_number = ? AND password = ?";
    
    try (Connection conn = DBConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        
        pstmt.setString(1, studentNumber);
        pstmt.setString(2, password);
        
        ResultSet rs = pstmt.executeQuery();
        if (rs.next()) {
            System.out.println("✓ STUDENT FOUND: " + studentNumber);
            return new Student(
                rs.getString("student_number"),
                rs.getString("name"),
                rs.getString("password")
            );
        } else {
            System.out.println("✗ STUDENT NOT FOUND: " + studentNumber);
        }
    } catch (SQLException e) {
        System.err.println("Error authenticating student: " + e.getMessage());
    }
    return null;
    }
}