package com.studentenrolment.client;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LoginGUI extends JFrame {
    private Client client;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    
    public LoginGUI() {
        initializeClient();
        initializeUI();
    }
    
    public LoginGUI(Client existingClient) {
        this.client = existingClient;
        initializeUI();
    }
    
    private void initializeClient() {
        client = new Client();
        if (!client.connect()) {
            JOptionPane.showMessageDialog(this, "Cannot connect to server. Make sure server is running.");
            System.exit(1);
        }
    }
    
    private void initializeUI() {
        setTitle("Student Enrolment System - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 300);
        setLocationRelativeTo(null);
        setResizable(false);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Title
        JLabel titleLabel = new JLabel("Student Enrolment System", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        
        // Login form
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        
        formPanel.add(new JLabel("Username:"));
        usernameField = new JTextField();
        formPanel.add(usernameField);
        
        formPanel.add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        formPanel.add(passwordField);
        
        formPanel.add(new JLabel()); // Empty cell
        loginButton = new JButton("Login");
        formPanel.add(loginButton);
        
        mainPanel.add(formPanel, BorderLayout.CENTER);
        
        // Instructions
        JTextArea instructionArea = new JTextArea(
            "For admin login:\nUsername: admin\nPassword: admin123\n\n" +
            "For student login:\nUse your student number and password"
        );
        instructionArea.setEditable(false);
        instructionArea.setBackground(mainPanel.getBackground());
        instructionArea.setFont(new Font("Arial", Font.PLAIN, 12));
        mainPanel.add(new JScrollPane(instructionArea), BorderLayout.SOUTH);
        
        // Event handlers
        loginButton.addActionListener(new LoginHandler());
        passwordField.addActionListener(new LoginHandler());
        
        add(mainPanel);
    }
    
    private class LoginHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            
            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(LoginGUI.this, 
                    "Please enter both username and password");
                return;
            }
            
            if (client.authenticate(username, password)) {
                String role = client.getCurrentRole();
                JOptionPane.showMessageDialog(LoginGUI.this, 
                    "Login successful! Welcome " + role + ": " + username);
                
                dispose(); // Close login window
                
                SwingUtilities.invokeLater(() -> {
                    if (role.equals("admin")) {
                        new AdminGUI(client).setVisible(true);
                    } else {
                        new StudentGUI(client).setVisible(true);
                    }
                });
            } else {
                JOptionPane.showMessageDialog(LoginGUI.this, 
                    "Invalid username or password");
            }
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new LoginGUI().setVisible(true);
        });
    }
}