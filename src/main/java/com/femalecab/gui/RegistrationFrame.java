package com.femalecab.gui;

import com.femalecab.dao.DriverDAO;
import com.femalecab.dao.UserDAO;
import com.femalecab.models.Driver;
import com.femalecab.models.User;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

public class RegistrationFrame extends JFrame {
    private JTabbedPane tabbedPane;
    private UserDAO userDAO;
    private DriverDAO driverDAO;
    private String licenseImagePath = "";
    private String aadharImagePath = "";
    private String driverPhotoPath = "";  // NEW: For driver photo
    
    public RegistrationFrame() {
        userDAO = new UserDAO();
        driverDAO = new DriverDAO();
        
        setTitle("Female Cab Service - Registration");
        setSize(650, 800);  // Increased height to accommodate new field
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        
        initComponents();
    }
    
    private void initComponents() {
        tabbedPane = new JTabbedPane();
        
        // Passenger Registration Panel
        JPanel passengerPanel = createPassengerPanel();
        tabbedPane.addTab("Passenger Registration", passengerPanel);
        
        // Driver Registration Panel
        JPanel driverPanel = createDriverPanel();
        tabbedPane.addTab("Driver Registration", driverPanel);
        
        add(tabbedPane);
    }
    
    private String saveUploadedFile(File sourceFile) throws IOException {
        // Create uploads directory if it doesn't exist
        File uploadDir = new File("uploads");
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }
        // Generate unique filename to avoid conflicts
        String fileName = System.currentTimeMillis() + "_" + sourceFile.getName();
        Path destPath = Paths.get(uploadDir.getAbsolutePath(), fileName);
        Files.copy(sourceFile.toPath(), destPath, StandardCopyOption.REPLACE_EXISTING);
        return destPath.toString(); // Return absolute path
    }
    
    private JPanel createPassengerPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Form fields
        JTextField nameField = new JTextField(20);
        JTextField emailField = new JTextField(20);
        JTextField phoneField = new JTextField(20);
        JPasswordField passwordField = new JPasswordField(20);
        JTextField addressField = new JTextField(20);
        JTextField dobField = new JTextField(20);
        
        int row = 0;
        addField(panel, "Full Name:", nameField, gbc, row++);
        addField(panel, "Email:", emailField, gbc, row++);
        addField(panel, "Phone:", phoneField, gbc, row++);
        addField(panel, "Password:", passwordField, gbc, row++);
        addField(panel, "Address:", addressField, gbc, row++);
        addField(panel, "Date of Birth (YYYY-MM-DD):", dobField, gbc, row++);
        
        JButton registerButton = new JButton("Register as Passenger");
        registerButton.setBackground(new Color(255, 105, 180));
        registerButton.setForeground(Color.WHITE);
        registerButton.addActionListener(e -> {
            String name = nameField.getText();
            String email = emailField.getText();
            String phone = phoneField.getText();
            String password = new String(passwordField.getPassword());
            String address = addressField.getText();
            String dob = dobField.getText();
            
            if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all required fields");
                return;
            }
            
            if (userDAO.isEmailExists(email)) {
                JOptionPane.showMessageDialog(this, "Email already registered!");
                return;
            }
            
            if (userDAO.isPhoneExists(phone)) {
                JOptionPane.showMessageDialog(this, "Phone number already registered!");
                return;
            }
            
            try {
                java.sql.Date dateOfBirth = java.sql.Date.valueOf(dob);
                User user = new User(name, email, phone, password, address, dateOfBirth);
                
                if (userDAO.registerUser(user)) {
                    JOptionPane.showMessageDialog(this, "Registration successful! Please login.");
                    new LoginFrame().setVisible(true);
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this, "Registration failed!");
                }
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, "Invalid date format! Use YYYY-MM-DD");
            }
        });
        
        gbc.gridy = row;
        gbc.gridwidth = 2;
        panel.add(registerButton, gbc);
        
        JButton backButton = new JButton("Back to Login");
        gbc.gridy = row + 1;
        backButton.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
        panel.add(backButton, gbc);
        
        return panel;
    }
    
    private JPanel createDriverPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        
        // Form fields
        JTextField nameField = new JTextField(20);
        JTextField emailField = new JTextField(20);
        JTextField phoneField = new JTextField(20);
        JPasswordField passwordField = new JPasswordField(20);
        JTextField addressField = new JTextField(20);
        JTextField licenseField = new JTextField(20);
        JTextField aadharField = new JTextField(20);
        JTextField vehicleNumField = new JTextField(20);
        JTextField vehicleModelField = new JTextField(20);
        JTextField vehicleColorField = new JTextField(20);
        
        // File chooser components
        JButton licenseButton = new JButton("Choose License Image");
        JLabel licenseLabel = new JLabel("No file chosen");
        JButton aadharButton = new JButton("Choose Aadhar Image");
        JLabel aadharLabel = new JLabel("No file chosen");
        
        // NEW: Driver Photo components
        JButton photoButton = new JButton("Choose Driver Photo");
        JLabel photoLabel = new JLabel("No file chosen");
        
        // License file chooser
        licenseButton.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            FileNameExtensionFilter filter = new FileNameExtensionFilter(
                "Image files (jpg, jpeg, png, gif)", "jpg", "jpeg", "png", "gif");
            chooser.setFileFilter(filter);
            int result = chooser.showOpenDialog(this);
            if (result == JFileChooser.APPROVE_OPTION) {
                File selectedFile = chooser.getSelectedFile();
                // Check file size (limit to 5MB)
                if (selectedFile.length() > 5 * 1024 * 1024) {
                    JOptionPane.showMessageDialog(this, "File size should be less than 5MB");
                    return;
                }
                try {
                    String destPath = saveUploadedFile(selectedFile);
                    licenseImagePath = destPath;
                    licenseLabel.setText(selectedFile.getName());
                    licenseLabel.setForeground(new Color(0, 150, 0));
                    JOptionPane.showMessageDialog(this, "License image uploaded successfully!");
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(this, "Error saving file: " + ex.getMessage());
                }
            }
        });
        
        // Aadhar file chooser
        aadharButton.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            FileNameExtensionFilter filter = new FileNameExtensionFilter(
                "Image files (jpg, jpeg, png, gif)", "jpg", "jpeg", "png", "gif");
            chooser.setFileFilter(filter);
            int result = chooser.showOpenDialog(this);
            if (result == JFileChooser.APPROVE_OPTION) {
                File selectedFile = chooser.getSelectedFile();
                // Check file size (limit to 5MB)
                if (selectedFile.length() > 5 * 1024 * 1024) {
                    JOptionPane.showMessageDialog(this, "File size should be less than 5MB");
                    return;
                }
                try {
                    String destPath = saveUploadedFile(selectedFile);
                    aadharImagePath = destPath;
                    aadharLabel.setText(selectedFile.getName());
                    aadharLabel.setForeground(new Color(0, 150, 0));
                    JOptionPane.showMessageDialog(this, "Aadhar image uploaded successfully!");
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(this, "Error saving file: " + ex.getMessage());
                }
            }
        });
        
        // NEW: Driver Photo file chooser
        photoButton.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            FileNameExtensionFilter filter = new FileNameExtensionFilter(
                "Image files (jpg, jpeg, png, gif)", "jpg", "jpeg", "png", "gif");
            chooser.setFileFilter(filter);
            int result = chooser.showOpenDialog(this);
            if (result == JFileChooser.APPROVE_OPTION) {
                File selectedFile = chooser.getSelectedFile();
                // Check file size (limit to 5MB)
                if (selectedFile.length() > 5 * 1024 * 1024) {
                    JOptionPane.showMessageDialog(this, "File size should be less than 5MB");
                    return;
                }
                try {
                    String destPath = saveUploadedFile(selectedFile);
                    driverPhotoPath = destPath;
                    photoLabel.setText(selectedFile.getName());
                    photoLabel.setForeground(new Color(0, 150, 0));
                    JOptionPane.showMessageDialog(this, "Driver photo uploaded successfully!");
                } catch (IOException ex) {
                    JOptionPane.showMessageDialog(this, "Error saving file: " + ex.getMessage());
                }
            }
        });
        
        int row = 0;
        addField(panel, "Full Name:", nameField, gbc, row++);
        addField(panel, "Email:", emailField, gbc, row++);
        addField(panel, "Phone:", phoneField, gbc, row++);
        addField(panel, "Password:", passwordField, gbc, row++);
        addField(panel, "Address:", addressField, gbc, row++);
        addField(panel, "License Number:", licenseField, gbc, row++);
        addField(panel, "Aadhar Number:", aadharField, gbc, row++);
        addField(panel, "Vehicle Number:", vehicleNumField, gbc, row++);
        addField(panel, "Vehicle Model:", vehicleModelField, gbc, row++);
        addField(panel, "Vehicle Color:", vehicleColorField, gbc, row++);
        
        // Add license image row
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        panel.add(new JLabel("License Image:"), gbc);
        gbc.gridx = 1;
        panel.add(licenseButton, gbc);
        row++;
        
        gbc.gridx = 1;
        gbc.gridy = row;
        panel.add(licenseLabel, gbc);
        row++;
        
        // Add aadhar image row
        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel("Aadhar Image:"), gbc);
        gbc.gridx = 1;
        panel.add(aadharButton, gbc);
        row++;
        
        gbc.gridx = 1;
        gbc.gridy = row;
        panel.add(aadharLabel, gbc);
        row++;
        
        // NEW: Add driver photo row
        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel("Driver Photo:"), gbc);
        gbc.gridx = 1;
        panel.add(photoButton, gbc);
        row++;
        
        gbc.gridx = 1;
        gbc.gridy = row;
        panel.add(photoLabel, gbc);
        row++;
        
        JButton registerButton = new JButton("Register as Driver");
        registerButton.setBackground(new Color(255, 105, 180));
        registerButton.setForeground(Color.WHITE);
        registerButton.addActionListener(e -> {
            String name = nameField.getText();
            String email = emailField.getText();
            String phone = phoneField.getText();
            String password = new String(passwordField.getPassword());
            String address = addressField.getText();
            String license = licenseField.getText();
            String aadhar = aadharField.getText();
            String vehicleNum = vehicleNumField.getText();
            String vehicleModel = vehicleModelField.getText();
            String vehicleColor = vehicleColorField.getText();
            
            // Validation
            if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all required fields");
                return;
            }
            
            if (licenseImagePath.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please upload license image");
                return;
            }
            
            if (aadharImagePath.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please upload aadhar image");
                return;
            }
            
            // NEW: Validate driver photo
            if (driverPhotoPath.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please upload driver photo");
                return;
            }
            
            // Check if email already exists in drivers table
            // You may want to add a method to check this in DriverDAO
            
            // UPDATED: Include driver photo in constructor
            Driver driver = new Driver(name, email, phone, password, address, 
                license, aadhar, vehicleNum, vehicleModel, vehicleColor,
                licenseImagePath, aadharImagePath, driverPhotoPath);
            
            if (driverDAO.registerDriver(driver)) {
                JOptionPane.showMessageDialog(this, 
                    "Registration successful! Please wait for admin verification.\n" +
                    "Your documents and photo will be reviewed by admin.");
                new LoginFrame().setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Registration failed! Email may already exist.");
            }
        });
        
        gbc.gridy = row;
        gbc.gridwidth = 2;
        panel.add(registerButton, gbc);
        row++;
        
        JButton backButton = new JButton("Back to Login");
        gbc.gridy = row;
        backButton.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
        panel.add(backButton, gbc);
        
        return panel;
    }
    
    private void addField(JPanel panel, String label, JComponent field, 
                         GridBagConstraints gbc, int row) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        panel.add(new JLabel(label), gbc);
        
        gbc.gridx = 1;
        panel.add(field, gbc);
    }
}