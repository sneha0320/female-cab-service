package com.femalecab.gui;

import com.femalecab.dao.DriverDAO;
import com.femalecab.dao.UserDAO;
import com.femalecab.models.Driver;
import com.femalecab.models.User;
import com.femalecab.utils.SessionManager;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;

public class LoginFrame extends JFrame {
    private JTextField emailField;
    private JPasswordField passwordField;
    private JComboBox<String> userTypeCombo;
    private UserDAO userDAO;
    private DriverDAO driverDAO;
    
    public LoginFrame() {
        userDAO = new UserDAO();
        driverDAO = new DriverDAO();
        
        setTitle("Female Cab Service");
        setSize(480, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setUndecorated(true);
        setShape(new RoundRectangle2D.Double(0, 0, 480, 600, 30, 30));
        
        initComponents();
    }
    
    private void initComponents() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(null);
        mainPanel.setBackground(new Color(255, 245, 245));
        mainPanel.setBorder(BorderFactory.createLineBorder(new Color(255, 105, 180), 2));
        
        // Close Button
        JButton closeButton = new JButton("✕");
        closeButton.setBounds(445, 12, 25, 25);
        closeButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        closeButton.setBackground(new Color(255, 105, 180));
        closeButton.setForeground(Color.WHITE);
        closeButton.setBorderPainted(false);
        closeButton.setFocusPainted(false);
        closeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeButton.addActionListener(e -> System.exit(0));
        mainPanel.add(closeButton);
        
        // Logo Circle Background
        JPanel logoCircle = new JPanel();
        logoCircle.setBounds(180, 25, 120, 120);
        logoCircle.setBackground(new Color(255, 105, 180));
        logoCircle.setLayout(new GridBagLayout());
        
        JLabel logoIcon = new JLabel("🚕");
        logoIcon.setFont(new Font("Segoe UI", Font.PLAIN, 65));
        logoIcon.setForeground(Color.WHITE);
        logoCircle.add(logoIcon);
        mainPanel.add(logoCircle);
        
        // Title
        JLabel titleLabel = new JLabel("Female Cab Service");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(new Color(255, 105, 180));
        titleLabel.setBounds(120, 160, 260, 35);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        mainPanel.add(titleLabel);
        
        JLabel subtitleLabel = new JLabel("Safe & Secure Travel for Women");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitleLabel.setForeground(Color.GRAY);
        subtitleLabel.setBounds(135, 195, 220, 25);
        subtitleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        mainPanel.add(subtitleLabel);
        
        // User Type
        JLabel userTypeLabel = new JLabel("Login as:");
        userTypeLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        userTypeLabel.setBounds(50, 240, 80, 25);
        mainPanel.add(userTypeLabel);
        
        userTypeCombo = new JComboBox<>(new String[]{"Passenger", "Driver", "Admin"});
        userTypeCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        userTypeCombo.setBounds(140, 240, 280, 38);
        userTypeCombo.setBackground(Color.WHITE);
        userTypeCombo.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        userTypeCombo.setCursor(new Cursor(Cursor.HAND_CURSOR));
        mainPanel.add(userTypeCombo);
        
        // Email Field
        JLabel emailLabel = new JLabel("📧 Email");
        emailLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        emailLabel.setBounds(50, 300, 80, 25);
        mainPanel.add(emailLabel);
        
        emailField = new JTextField();
        emailField.setBounds(140, 298, 280, 38);
        emailField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        emailField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220)),
            BorderFactory.createEmptyBorder(5, 12, 5, 12)
        ));
        mainPanel.add(emailField);
        
        // Password Field
        JLabel passwordLabel = new JLabel("🔒 Password");
        passwordLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        passwordLabel.setBounds(50, 360, 80, 25);
        mainPanel.add(passwordLabel);
        
        passwordField = new JPasswordField();
        passwordField.setBounds(140, 358, 280, 38);
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        passwordField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220)),
            BorderFactory.createEmptyBorder(5, 12, 5, 12)
        ));
        mainPanel.add(passwordField);
        
        // Login Button
        JButton loginButton = new JButton("Login");
        loginButton.setBounds(140, 420, 280, 45);
        loginButton.setBackground(new Color(255, 105, 180));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        loginButton.setBorderPainted(false);
        loginButton.setFocusPainted(false);
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginButton.addActionListener(e -> login());
        mainPanel.add(loginButton);
        
        // Register Link
        JButton registerButton = new JButton("New User? Register Here");
        registerButton.setBounds(140, 480, 280, 32);
        registerButton.setForeground(new Color(255, 105, 180));
        registerButton.setBorderPainted(false);
        registerButton.setContentAreaFilled(false);
        registerButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        registerButton.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        registerButton.addActionListener(e -> {
            new RegistrationFrame().setVisible(true);
            dispose();
        });
        mainPanel.add(registerButton);
        
        // Footer
        JLabel footerLabel = new JLabel("© 2024 Female Cab Service | All Rights Reserved");
        footerLabel.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        footerLabel.setForeground(Color.GRAY);
        footerLabel.setBounds(110, 530, 280, 20);
        mainPanel.add(footerLabel);
        
        add(mainPanel);
    }
    
    private void login() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        String userType = (String) userTypeCombo.getSelectedItem();
        
        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter email and password", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (userType.equals("Passenger")) {
            User user = userDAO.loginUser(email, password);
            if (user != null) {
                SessionManager.getInstance().setPassengerSession(user.getUserId(), user.getFullName(), user.getEmail());
                new PassengerDashboard().setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid email or password", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else if (userType.equals("Driver")) {
            Driver driver = driverDAO.loginDriver(email, password);
            if (driver != null) {
                if (!driver.isVerified()) {
                    JOptionPane.showMessageDialog(this, "Your account is pending verification.\nPlease wait for admin approval.", "Pending", JOptionPane.WARNING_MESSAGE);
                } else {
                    SessionManager.getInstance().setDriverSession(driver.getDriverId(), driver.getFullName(), driver.getEmail());
                    new DriverDashboard().setVisible(true);
                    dispose();
                }
            } else {
                JOptionPane.showMessageDialog(this, "Invalid email or password", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            if (email.equals("admin@female-cab.com") && password.equals("admin123")) {
                SessionManager.getInstance().setAdminSession("Admin", email);
                new AdminDashboard().setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Invalid admin credentials", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}