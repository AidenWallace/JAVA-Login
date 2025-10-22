package com.studentenrolment.model;

import java.io.Serializable;

public class Enrolment implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private String studentNumber;
    private String courseCode;
    
    public Enrolment() {}
    
    public Enrolment(String studentNumber, String courseCode) {
        this.studentNumber = studentNumber;
        this.courseCode = courseCode;
    }
    
    // Getters and setters
    public String getStudentNumber() { return studentNumber; }
    public void setStudentNumber(String studentNumber) { this.studentNumber = studentNumber; }
    
    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }
}