package com.studentenrolment.client;

import com.studentenrolment.model.Course;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

public class StudentGUI extends JFrame {
    private Client client;
    private String studentNumber;
    
    public StudentGUI(Client client) {
        this.client = client;
        this.studentNumber = client.getCurrentUser();
        initializeUI();
    }
    
    private void initializeUI() {
        setTitle("Student Enrolment System - Student Panel");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 500);
        setLocationRelativeTo(null);
        
        JTabbedPane tabbedPane = new JTabbedPane();
        
        // Enrol in courses tab
        tabbedPane.addTab("Enrol in Courses", createEnrolmentPanel());
        
        // My courses tab
        tabbedPane.addTab("My Courses", createMyCoursesPanel());
        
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
    
    private JPanel createEnrolmentPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Welcome label
        JLabel welcomeLabel = new JLabel("Welcome, Student: " + studentNumber, JLabel.CENTER);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 16));
        panel.add(welcomeLabel, BorderLayout.NORTH);
        
        // Courses list
        DefaultListModel<Course> listModel = new DefaultListModel<>();
        JList<Course> coursesList = new JList<>(listModel);
        panel.add(new JScrollPane(coursesList), BorderLayout.CENTER);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton enrolButton = new JButton("Enrol in Selected Course");
        JButton refreshButton = new JButton("Refresh Courses");
        
        buttonPanel.add(enrolButton);
        buttonPanel.add(refreshButton);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        // Event handlers
        enrolButton.addActionListener(e -> {
            Course selectedCourse = coursesList.getSelectedValue();
            if (selectedCourse == null) {
                JOptionPane.showMessageDialog(this, "Please select a course to enrol in");
                return;
            }
            
            int confirm = JOptionPane.showConfirmDialog(this,
                "Enrol in course: " + selectedCourse.getCourseCode() + " - " + selectedCourse.getTitle() + "?",
                "Confirm Enrolment", JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                if (client.enrolStudent(studentNumber, selectedCourse.getCourseCode())) {
                    JOptionPane.showMessageDialog(this, "Successfully enrolled in course!");
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to enrol in course. You might already be enrolled.");
                }
            }
        });
        
        refreshButton.addActionListener(e -> refreshCoursesList(listModel));
        
        // Load initial courses
        refreshCoursesList(listModel);
        
        return panel;
    }
    
    private JPanel createMyCoursesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Title
        JLabel titleLabel = new JLabel("My Enrolled Courses", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        panel.add(titleLabel, BorderLayout.NORTH);
        
        // Courses list
        DefaultListModel<Course> listModel = new DefaultListModel<>();
        JList<Course> coursesList = new JList<>(listModel);
        panel.add(new JScrollPane(coursesList), BorderLayout.CENTER);
        
        // Refresh button
        JButton refreshButton = new JButton("Refresh My Courses");
        panel.add(refreshButton, BorderLayout.SOUTH);
        
        // Event handler
        refreshButton.addActionListener(e -> {
            listModel.clear();
            List<Course> myCourses = client.getCoursesForStudent(studentNumber);
            if (myCourses != null) {
                for (Course course : myCourses) {
                    listModel.addElement(course);
                }
            }
        });
        
        // Load initial enrolled courses
        refreshButton.doClick();
        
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
    
   private void logout() {
    dispose();
    
    SwingUtilities.invokeLater(() -> {
        new LoginGUI(client).setVisible(true);
    });
}
}