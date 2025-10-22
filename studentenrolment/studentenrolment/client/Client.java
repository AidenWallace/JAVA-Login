package com.studentenrolment.client;

import com.studentenrolment.model.*;
import java.io.*;
import java.net.*;
import java.util.List;
import javax.swing.*;

public class Client {
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 1111;
    
    private Socket socket;
    private ObjectOutputStream output;
    private ObjectInputStream input;
    private String currentUser;
    private String currentRole;
    private boolean connected = false;
    
    public boolean connect() {
        try {
            System.out.println("Connecting to server at " + SERVER_HOST + ":" + SERVER_PORT);
            socket = new Socket(SERVER_HOST, SERVER_PORT);
            output = new ObjectOutputStream(socket.getOutputStream());
            input = new ObjectInputStream(socket.getInputStream());
            connected = true;
            System.out.println("Connected to server successfully!");
            return true;
        } catch (IOException e) {
            System.err.println("Cannot connect to server: " + e.getMessage());
            connected = false;
            showError("Cannot connect to server", 
                     "Make sure the server is running on " + SERVER_HOST + ":" + SERVER_PORT);
            return false;
        }
    }
    
    public boolean isConnected() {
        return connected && socket != null && !socket.isClosed();
    }
    
    public boolean authenticate(String username, String password) {
        if (!isConnected()) {
            showError("Not Connected", "Please check server connection");
            return false;
        }
        
        try {
            output.writeObject("AUTHENTICATE");
            output.writeObject(username);
            output.writeObject(password);
            
            String response = (String) input.readObject();
            if (response.equals("SUCCESS")) {
                currentUser = username;
                currentRole = (String) input.readObject();
                return true;
            }
        } catch (IOException | ClassNotFoundException e) {
            handleConnectionError("Authentication error: " + e.getMessage());
        }
        return false;
    }
    
    public List<Course> getCourses() {
        if (!isConnected()) {
            showError("Not Connected", "Please check server connection");
            return null;
        }
        
        try {
            output.writeObject("GET_COURSES");
            return (List<Course>) input.readObject();
        } catch (IOException | ClassNotFoundException e) {
            handleConnectionError("Error getting courses: " + e.getMessage());
            return null;
        }
    }
    
    public boolean addCourse(Course course) {
        if (!isConnected()) {
            showError("Not Connected", "Please check server connection");
            return false;
        }
        
        try {
            output.writeObject("ADD_COURSE");
            output.writeObject(course);
            
            String response = (String) input.readObject();
            return response.equals("SUCCESS");
        } catch (IOException | ClassNotFoundException e) {
            handleConnectionError("Error adding course: " + e.getMessage());
            return false;
        }
    }
    
    public boolean addStudent(Student student) {
        if (!isConnected()) {
            showError("Not Connected", "Please check server connection");
            return false;
        }
        
        try {
            output.writeObject("ADD_STUDENT");
            output.writeObject(student);
            
            String response = (String) input.readObject();
            return response.equals("SUCCESS");
        } catch (IOException | ClassNotFoundException e) {
            handleConnectionError("Error adding student: " + e.getMessage());
            return false;
        }
    }
    
    public List<Student> getStudentsForCourse(String courseCode) {
        if (!isConnected()) {
            showError("Not Connected", "Please check server connection");
            return null;
        }
        
        try {
            output.writeObject("GET_STUDENTS_FOR_COURSE");
            output.writeObject(courseCode);
            return (List<Student>) input.readObject();
        } catch (IOException | ClassNotFoundException e) {
            handleConnectionError("Error getting students: " + e.getMessage());
            return null;
        }
    }
    
    public List<Course> getCoursesForStudent(String studentNumber) {
        if (!isConnected()) {
            showError("Not Connected", "Please check server connection");
            return null;
        }
        
        try {
            output.writeObject("GET_COURSES_FOR_STUDENT");
            output.writeObject(studentNumber);
            return (List<Course>) input.readObject();
        } catch (IOException | ClassNotFoundException e) {
            handleConnectionError("Error getting courses: " + e.getMessage());
            return null;
        }
    }
    
    public boolean enrolStudent(String studentNumber, String courseCode) {
        if (!isConnected()) {
            showError("Not Connected", "Please check server connection");
            return false;
        }
        
        try {
            output.writeObject("ENROL_STUDENT");
            output.writeObject(new Enrolment(studentNumber, courseCode));
            
            String response = (String) input.readObject();
            return response.equals("SUCCESS");
        } catch (IOException | ClassNotFoundException e) {
            handleConnectionError("Error enrolling student: " + e.getMessage());
            return false;
        }
    }
    
   public void logout() {
    // Don't actually close the connection when logging out
    // Just reset user info
    currentUser = null;
    currentRole = null;
    
    // Optional: Send logout notification to server without closing connection
    if (isConnected()) {
        try {
            output.writeObject("LOGOUT");
            output.flush();
        } catch (IOException e) {
            System.err.println("Error sending logout: " + e.getMessage());
        }
    }
}
    private void handleConnectionError(String message) {
        System.err.println(message);
        connected = false;
        showError("Connection Lost", "Server connection lost. Please restart the application.");
    }
    
    private void showError(String title, String message) {
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(null, message, title, JOptionPane.ERROR_MESSAGE);
        });
    }
    
    public String getCurrentUser() {
        return currentUser;
    }
    
    public String getCurrentRole() {
        return currentRole;
    }
}