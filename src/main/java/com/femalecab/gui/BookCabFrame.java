package com.femalecab.gui;

import com.femalecab.dao.RideDAO;
import com.femalecab.models.Ride;
import com.femalecab.utils.SessionManager;
import javax.swing.*;
import java.awt.*;

public class BookCabFrame extends JFrame {
    private JTextField pickupField;
    private JTextField dropField;
    private JTextField distanceField;
    private JLabel fareLabel;
    private RideDAO rideDAO;
    
    public BookCabFrame() {
        rideDAO = new RideDAO();
        
        setTitle("Book a Cab");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        
        initComponents();
    }
    
    private void initComponents() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        JLabel titleLabel = new JLabel("Book Your Safe Ride");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setForeground(new Color(255, 105, 180));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);
        
        // Pickup Location
        JLabel pickupLabel = new JLabel("Pickup Location:");
        pickupLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        panel.add(pickupLabel, gbc);
        
        pickupField = new JTextField(25);
        gbc.gridx = 1;
        panel.add(pickupField, gbc);
        
        // Drop Location
        JLabel dropLabel = new JLabel("Drop Location:");
        dropLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(dropLabel, gbc);
        
        dropField = new JTextField(25);
        gbc.gridx = 1;
        panel.add(dropField, gbc);
        
        // Distance
        JLabel distanceLabel = new JLabel("Distance (km):");
        distanceLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(distanceLabel, gbc);
        
        distanceField = new JTextField(10);
        gbc.gridx = 1;
        panel.add(distanceField, gbc);
        
        JButton calculateButton = new JButton("Calculate Fare");
        calculateButton.addActionListener(e -> calculateFare());
        gbc.gridy = 4;
        gbc.gridx = 1;
        panel.add(calculateButton, gbc);
        
        // Fare
        JLabel fareTextLabel = new JLabel("Estimated Fare:");
        fareTextLabel.setFont(new Font("Arial", Font.BOLD, 14));
        gbc.gridx = 0;
        gbc.gridy = 5;
        panel.add(fareTextLabel, gbc);
        
        fareLabel = new JLabel("₹0.00");
        fareLabel.setFont(new Font("Arial", Font.BOLD, 18));
        fareLabel.setForeground(new Color(255, 105, 180));
        gbc.gridx = 1;
        panel.add(fareLabel, gbc);
        
        // Book Button
        JButton bookButton = new JButton("Confirm Booking");
        bookButton.setBackground(new Color(255, 105, 180));
        bookButton.setForeground(Color.WHITE);
        bookButton.setFont(new Font("Arial", Font.BOLD, 14));
        bookButton.addActionListener(e -> bookRide());
        gbc.gridy = 6;
        panel.add(bookButton, gbc);
        
        // Back Button
        JButton backButton = new JButton("Back to Dashboard");
        backButton.addActionListener(e -> {
            new PassengerDashboard().setVisible(true);
            dispose();
        });
        gbc.gridy = 7;
        panel.add(backButton, gbc);
        
        add(panel);
    }
    
    private void calculateFare() {
        try {
            double distance = Double.parseDouble(distanceField.getText());
            double fare = distance * 15; // ₹15 per km
            fareLabel.setText(String.format("₹%.2f", fare));
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter valid distance");
        }
    }
    
    private void bookRide() {
        String pickup = pickupField.getText();
        String drop = dropField.getText();
        String fareText = fareLabel.getText().replace("₹", "");
        
        if (pickup.isEmpty() || drop.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter pickup and drop locations");
            return;
        }
        
        try {
            double fare = Double.parseDouble(fareText);
            int passengerId = SessionManager.getInstance().getUserId();
            
            Ride ride = new Ride(passengerId, pickup, drop, fare);
            int rideId = rideDAO.createRide(ride);
            
            if (rideId > 0) {
                JOptionPane.showMessageDialog(this, 
                    "Ride booked successfully!\nRide ID: " + rideId + 
                    "\nWaiting for driver confirmation...");
                new PassengerDashboard().setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to book ride!");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error booking ride!");
        }
    }
}