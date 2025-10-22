package com.studentenrolment.dao;

import com.studentenrolment.model.Enrolment;
import com.studentenrolment.model.Student;
import com.studentenrolment.model.Course;
import com.studentenrolment.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EnrolmentDAO {
    
    public boolean enrolStudent(Enrolment enrolment) {
        String sql = "INSERT INTO enrolments (student_number, course_code) VALUES (?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, enrolment.getStudentNumber());
            pstmt.setString(2, enrolment.getCourseCode());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error enrolling student: " + e.getMessage());
            return false;
        }
    }
    
    public List<Course> getCoursesForStudent(String studentNumber) {
        List<Course> courses = new ArrayList<>();
        String sql = "SELECT c.* FROM courses c " +
                    "JOIN enrolments e ON c.course_code = e.course_code " +
                    "WHERE e.student_number = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, studentNumber);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                courses.add(new Course(
                    rs.getString("course_code"),
                    rs.getString("title"),
                    rs.getInt("capacity")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error getting courses for student: " + e.getMessage());
        }
        return courses;
    }
    
    public List<Student> getStudentsForCourse(String courseCode) {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT s.* FROM students s " +
                    "JOIN enrolments e ON s.student_number = e.student_number " +
                    "WHERE e.course_code = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, courseCode);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                students.add(new Student(
                    rs.getString("student_number"),
                    rs.getString("name"),
                    rs.getString("password")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error getting students for course: " + e.getMessage());
        }
        return students;
    }
    
    public boolean isEnrolled(String studentNumber, String courseCode) {
        String sql = "SELECT * FROM enrolments WHERE student_number = ? AND course_code = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, studentNumber);
            pstmt.setString(2, courseCode);
            
            ResultSet rs = pstmt.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            System.err.println("Error checking enrolment: " + e.getMessage());
            return false;
        }
    }
}