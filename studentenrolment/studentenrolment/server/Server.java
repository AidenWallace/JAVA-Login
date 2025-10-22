package com.studentenrolment.server;

import com.studentenrolment.dao.*;
import com.studentenrolment.model.*;
import com.studentenrolment.util.DBConnection;
import java.io.*;
import java.net.*;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class Server {
    private static final int PORT = 1111;
    private ServerSocket serverSocket;
    private boolean running;
    
    private UserDAO userDAO;
    private StudentDAO studentDAO;
    private CourseDAO courseDAO;
    private EnrolmentDAO enrolmentDAO;
    
    public Server() {
        System.out.println("🔄 Initializing server...");
        
        // Initialize database connection FIRST, before any clients connect
        initializeDatabase();
        
        // Then initialize DAOs
        this.userDAO = new UserDAO();
        this.studentDAO = new StudentDAO();
        this.courseDAO = new CourseDAO();
        this.enrolmentDAO = new EnrolmentDAO();
        
        System.out.println(" Server initialization complete");
    }
    
    private void initializeDatabase() {
        System.out.println("🔄 Initializing database...");
        try {
            Connection conn = DBConnection.getConnection();
            if (conn != null && !conn.isClosed()) {
                System.out.println(" Database ready for connections");
            } else {
                System.err.println("Database initialization failed");
            }
        } catch (SQLException e) {
            System.err.println(" Database initialization error: " + e.getMessage());
        }
    }
    
    public void start() {
        try {
            serverSocket = new ServerSocket(PORT);
            running = true;
            
            System.out.println("=== STUDENT ENROLMENT SERVER ===");
            System.out.println("Server started on port " + PORT);
            System.out.println(" Database is ready");
            System.out.println(" Waiting for client connections...");
            System.out.println("Type 'stop' to shutdown server");
            
            // Start console input listener for shutdown
            new ConsoleHandler().start();
            
            while (running) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Client connected: " + clientSocket.getInetAddress());
                
                // Handle each client in a separate thread
                new ClientHandler(clientSocket).start();
            }
        } catch (IOException e) {
            if (!running) {
                System.out.println("Server stopped successfully");
            } else {
                System.err.println("Server error: " + e.getMessage());
            }
        } finally {
            stop();
        }
    }
    
    public void stop() {
        running = false;
        try {
            if (serverSocket != null) {
                serverSocket.close();
            }
            DBConnection.closeConnection();
            System.out.println("Server shutdown complete");
        } catch (IOException e) {
            System.err.println("Error stopping server: " + e.getMessage());
        }
    }
    
    // Simple console handler for stopping the server
    private class ConsoleHandler extends Thread {
        @Override
        public void run() {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in))) {
                while (running) {
                    String input = reader.readLine();
                    if ("stop".equalsIgnoreCase(input)) {
                        System.out.println("Shutdown command received...");
                        running = false;
                        // Close server socket to break the accept() loop
                        if (serverSocket != null) {
                            serverSocket.close();
                        }
                        break;
                    }
                }
            } catch (IOException e) {
                // Ignore IO exceptions on console read
            }
        }
    }
    
    private class ClientHandler extends Thread {
        private Socket clientSocket;
        private ObjectInputStream input;
        private ObjectOutputStream output;
        
        public ClientHandler(Socket socket) {
            this.clientSocket = socket;
        }
        
        @Override
        public void run() {
            try {
                output = new ObjectOutputStream(clientSocket.getOutputStream());
                input = new ObjectInputStream(clientSocket.getInputStream());
                
                while (running) {
                    // Read request from client
                    Object request = input.readObject();
                    
                    if (request instanceof String) {
                        String command = (String) request;
                        
                        if (command.equals("AUTHENTICATE")) {
                            handleAuthentication();
                        } else if (command.equals("GET_COURSES")) {
                            handleGetCourses();
                        } else if (command.equals("ENROL_STUDENT")) {
                            handleEnrolStudent();
                        } else if (command.equals("ADD_COURSE")) {
                            handleAddCourse();
                        } else if (command.equals("ADD_STUDENT")) {
                            handleAddStudent();
                        } else if (command.equals("GET_STUDENTS_FOR_COURSE")) {
                            handleGetStudentsForCourse();
                        } else if (command.equals("GET_COURSES_FOR_STUDENT")) {
                            handleGetCoursesForStudent();
                        } else if (command.equals("LOGOUT")) {
                            break;
                        }
                    }
                }
            } catch (IOException | ClassNotFoundException e) {
                if (running) {
                    System.err.println("Client handler error: " + e.getMessage());
                }
            } finally {
                try {
                    clientSocket.close();
                    System.out.println("Client disconnected: " + clientSocket.getInetAddress());
                } catch (IOException e) {
                    System.err.println("Error closing client socket: " + e.getMessage());
                }
            }
        }
        
        private void handleAuthentication() throws IOException, ClassNotFoundException {
            String username = (String) input.readObject();
            String password = (String) input.readObject();
            
            System.out.println("Authenticating: " + username);
            
            // Try admin authentication first
            User user = userDAO.authenticate(username, password);
            if (user != null) {
                output.writeObject("SUCCESS");
                output.writeObject(user.getRole());
                System.out.println("✓ Login SUCCESS for user: " + username + " with role: " + user.getRole());
                return;
            }
            
            // Try student authentication
            Student student = studentDAO.authenticateStudent(username, password);
            if (student != null) {
                output.writeObject("SUCCESS");
                output.writeObject("student");
                System.out.println("✓ Login SUCCESS for student: " + username);
                return;
            }
            
            output.writeObject("FAILURE");
            System.out.println("✗ Login FAILED for user: " + username);
        }
        
        private void handleGetCourses() throws IOException {
            List<Course> courses = courseDAO.getAllCourses();
            output.writeObject(courses);
            System.out.println("Sent " + courses.size() + " courses to client");
        }
        
        private void handleEnrolStudent() throws IOException, ClassNotFoundException {
            Enrolment enrolment = (Enrolment) input.readObject();
            
            if (enrolmentDAO.enrolStudent(enrolment)) {
                output.writeObject("SUCCESS");
                System.out.println("✓ Enrolment: " + enrolment.getStudentNumber() + " → " + enrolment.getCourseCode());
            } else {
                output.writeObject("FAILURE");
                System.out.println("✗ Enrolment failed: " + enrolment.getStudentNumber() + " → " + enrolment.getCourseCode());
            }
        }
        
        private void handleAddCourse() throws IOException, ClassNotFoundException {
            Course course = (Course) input.readObject();
            
            if (courseDAO.addCourse(course)) {
                output.writeObject("SUCCESS");
                System.out.println("✓ Course added: " + course.getCourseCode() + " - " + course.getTitle());
            } else {
                output.writeObject("FAILURE");
                System.out.println("✗ Course add failed: " + course.getCourseCode());
            }
        }
        
        private void handleAddStudent() throws IOException, ClassNotFoundException {
            Student student = (Student) input.readObject();
            
            if (studentDAO.addStudent(student)) {
                output.writeObject("SUCCESS");
                System.out.println("✓ Student added: " + student.getStudentNumber() + " - " + student.getName());
            } else {
                output.writeObject("FAILURE");
                System.out.println("✗ Student add failed: " + student.getStudentNumber());
            }
        }
        
        private void handleGetStudentsForCourse() throws IOException, ClassNotFoundException {
            String courseCode = (String) input.readObject();
            List<Student> students = enrolmentDAO.getStudentsForCourse(courseCode);
            output.writeObject(students);
            System.out.println("Sent " + students.size() + " students for course: " + courseCode);
        }
        
        private void handleGetCoursesForStudent() throws IOException, ClassNotFoundException {
            String studentNumber = (String) input.readObject();
            List<Course> courses = enrolmentDAO.getCoursesForStudent(studentNumber);
            output.writeObject(courses);
            System.out.println("Sent " + courses.size() + " courses for student: " + studentNumber);
        }
    }
    
    public static void main(String[] args) {
        Server server = new Server();
        server.start();
    }
}