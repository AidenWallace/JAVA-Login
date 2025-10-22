package com.studentenrolment.client;

import com.studentenrolment.model.Course;
import com.studentenrolment.model.Student;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class AdminGUI extends JFrame {
    private Client client;
    private JTabbedPane tabbedPane;
    
    public AdminGUI(Client client) {
        this.client = client;
        initializeUI();
    }
    
    private void initializeUI() {
        setTitle("Student Enrolment System - Admin Panel");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        
        tabbedPane = new JTabbedPane();
        
        // Add course tab
        tabbedPane.addTab("Add Course", createAddCoursePanel());
        
        // Add student tab
        tabbedPane.addTab("Add Student", createAddStudentPanel());
        
        // View enrolments tab
        tabbedPane.addTab("View Enrolments", createViewEnrolmentsPanel());
        
        add(tabbedPane);
        
        // Menu bar
        JMenuBar menuBar = new JMenuBar();
        JMenu fileMenu = new JMenu("File");
        JMenuItem logoutMenuItem = new JMenuItem("Logout");
        logoutMenuItem.addActionListener(e -> logout());
        fileMenu.add(logoutMenuItem);
        menuBar.add(fileMenu);
        setJMenuBar(menuBar);
    }
    
    private JPanel createAddCoursePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Form panel
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        
        JLabel courseCodeLabel = new JLabel("Course Code:");
        JTextField courseCodeField = new JTextField();
        
        JLabel titleLabel = new JLabel("Title:");
        JTextField titleField = new JTextField();
        
        JLabel capacityLabel = new JLabel("Capacity:");
        JTextField capacityField = new JTextField();
        
        JButton addButton = new JButton("Add Course");
        
        formPanel.add(courseCodeLabel);
        formPanel.add(courseCodeField);
        formPanel.add(titleLabel);
        formPanel.add(titleField);
        formPanel.add(capacityLabel);
        formPanel.add(capacityField);
        formPanel.add(new JLabel()); // Empty cell
        formPanel.add(addButton);
        
        panel.add(formPanel, BorderLayout.NORTH);
        
        // Courses list
        DefaultListModel<Course> listModel = new DefaultListModel<>();
        JList<Course> coursesList = new JList<>(listModel);
        panel.add(new JScrollPane(coursesList), BorderLayout.CENTER);
        
        // Refresh button for courses list
        JButton refreshButton = new JButton("Refresh Courses List");
        panel.add(refreshButton, BorderLayout.SOUTH);
        
        // Event handlers
        addButton.addActionListener(e -> {
            String courseCode = courseCodeField.getText().trim();
            String title = titleField.getText().trim();
            String capacityText = capacityField.getText().trim();
            
            if (courseCode.isEmpty() || title.isEmpty() || capacityText.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields");
                return;
            }
            
            try {
                int capacity = Integer.parseInt(capacityText);
                Course course = new Course(courseCode, title, capacity);
                
                if (client.addCourse(course)) {
                    JOptionPane.showMessageDialog(this, "Course added successfully");
                    courseCodeField.setText("");
                    titleField.setText("");
                    capacityField.setText("");
                    refreshCoursesList(listModel);
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to add course");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Capacity must be a number");
            }
        });
        
        refreshButton.addActionListener(e -> refreshCoursesList(listModel));
        
        // Load initial courses
        refreshCoursesList(listModel);
        
        return panel;
    }
    
    private JPanel createAddStudentPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Form panel
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        
        JLabel studentNumberLabel = new JLabel("Student Number:");
        JTextField studentNumberField = new JTextField();
        
        JLabel nameLabel = new JLabel("Name:");
        JTextField nameField = new JTextField();
        
        JLabel passwordLabel = new JLabel("Password:");
        JTextField passwordField = new JTextField();
        
        JButton addButton = new JButton("Add Student");
        
        formPanel.add(studentNumberLabel);
        formPanel.add(studentNumberField);
        formPanel.add(nameLabel);
        formPanel.add(nameField);
        formPanel.add(passwordLabel);
        formPanel.add(passwordField);
        formPanel.add(new JLabel()); // Empty cell
        formPanel.add(addButton);
        
        panel.add(formPanel, BorderLayout.NORTH);
        
        // Students list
        DefaultListModel<Student> listModel = new DefaultListModel<>();
        JList<Student> studentsList = new JList<>(listModel);
        panel.add(new JScrollPane(studentsList), BorderLayout.CENTER);
        
        // Refresh button for students list
        JButton refreshButton = new JButton("Refresh Students List");
        panel.add(refreshButton, BorderLayout.SOUTH);
        
        // Event handlers
        addButton.addActionListener(e -> {
            String studentNumber = studentNumberField.getText().trim();
            String name = nameField.getText().trim();
            String password = passwordField.getText().trim();
            
            if (studentNumber.isEmpty() || name.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields");
                return;
            }
            
            Student student = new Student(studentNumber, name, password);
            
            if (client.addStudent(student)) {
                JOptionPane.showMessageDialog(this, "Student added successfully");
                studentNumberField.setText("");
                nameField.setText("");
                passwordField.setText("");
                refreshStudentsList(listModel);
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add student");
            }
        });
        
        refreshButton.addActionListener(e -> refreshStudentsList(listModel));
        
        // Load initial students
        refreshStudentsList(listModel);
        
        return panel;
    }
    
    private JPanel createViewEnrolmentsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Top panel for selection
        JPanel topPanel = new JPanel(new FlowLayout());
        
        JLabel choiceLabel = new JLabel("View by:");
        JComboBox<String> choiceCombo = new JComboBox<>(new String[]{"Course", "Student"});
        
        JLabel idLabel = new JLabel("Course Code:");
        JTextField idField = new JTextField(10);
        
        JButton viewButton = new JButton("View Enrolments");
        
        topPanel.add(choiceLabel);
        topPanel.add(choiceCombo);
        topPanel.add(idLabel);
        topPanel.add(idField);
        topPanel.add(viewButton);
        
        panel.add(topPanel, BorderLayout.NORTH);
        
        // Results area
        JTextArea resultsArea = new JTextArea();
        resultsArea.setEditable(false);
        panel.add(new JScrollPane(resultsArea), BorderLayout.CENTER);
        
        // Event handlers
        choiceCombo.addActionListener(e -> {
            String choice = (String) choiceCombo.getSelectedItem();
            if (choice.equals("Course")) {
                idLabel.setText("Course Code:");
            } else {
                idLabel.setText("Student Number:");
            }
        });
        
        viewButton.addActionListener(e -> {
            String choice = (String) choiceCombo.getSelectedItem();
            String id = idField.getText().trim();
            
            if (id.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter " + 
                    (choice.equals("Course") ? "course code" : "student number"));
                return;
            }
            
            if (choice.equals("Course")) {
                List<Student> students = client.getStudentsForCourse(id);
                if (students != null) {
                    StringBuilder sb = new StringBuilder();
                    sb.append("Students enrolled in course ").append(id).append(":\n\n");
                    for (Student student : students) {
                        sb.append(student.getStudentNumber()).append(" - ")
                          .append(student.getName()).append("\n");
                    }
                    resultsArea.setText(sb.toString());
                } else {
                    resultsArea.setText("No students found for course: " + id);
                }
            } else {
                List<Course> courses = client.getCoursesForStudent(id);
                if (courses != null) {
                    StringBuilder sb = new StringBuilder();
                    sb.append("Courses enrolled by student ").append(id).append(":\n\n");
                    for (Course course : courses) {
                        sb.append(course.getCourseCode()).append(" - ")
                          .append(course.getTitle()).append("\n");
                    }
                    resultsArea.setText(sb.toString());
                } else {
                    resultsArea.setText("No courses found for student: " + id);
                }
            }
        });
        
        return panel;
    }
    
    private void refreshCoursesList(DefaultListModel<Course> listModel) {
        listModel.clear();
        List<Course> courses = client.getCourses();
        if (courses != null) {
            for (Course course : courses) {
                listModel.addElement(course);
            }
        }
    }
    
    private void refreshStudentsList(DefaultListModel<Student> listModel) {
        listModel.clear();
        // For now, we'll leave this empty since we don't have a getAllStudents method
        // You can implement this later by adding the method to Client and Server
        JOptionPane.showMessageDialog(this, "Student list refresh not implemented yet. Check the console for student data.");
    }
    
   private void logout() {
    // Don't call client.logout() - this closes the connection
    // Instead, just dispose this window and show login
    dispose();
    
    SwingUtilities.invokeLater(() -> {
        // Reuse the same client connection
        new LoginGUI(client).setVisible(true);
    });
}
}