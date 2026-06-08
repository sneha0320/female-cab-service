package com.femalecab.gui;

import com.femalecab.dao.PaymentDAO;
import com.femalecab.models.Payment;
import javax.swing.*;
import java.awt.*;

public class PaymentFrame extends JFrame {
    private int rideId;
    private double amount;
    private PaymentDAO paymentDAO;
    private JComboBox<String> paymentMethodCombo;
    
    public PaymentFrame(int rideId, double amount) {
        this.rideId = rideId;
        this.amount = amount;
        this.paymentDAO = new PaymentDAO();
        
        setTitle("Payment");
        setSize(400, 300);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        
        initComponents();
    }
    
    private void initComponents() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        // Title
        JLabel titleLabel = new JLabel("Complete Payment");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(new Color(255, 105, 180));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);
        
        // Amount
        JLabel amountLabel = new JLabel("Amount to Pay:");
        amountLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        panel.add(amountLabel, gbc);
        
        JLabel amountValue = new JLabel(String.format("₹%.2f", amount));
        amountValue.setFont(new Font("Arial", Font.BOLD, 16));
        amountValue.setForeground(new Color(255, 105, 180));
        gbc.gridx = 1;
        panel.add(amountValue, gbc);
        
        // Payment Method
        JLabel methodLabel = new JLabel("Payment Method:");
        methodLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(methodLabel, gbc);
        
        paymentMethodCombo = new JComboBox<>(new String[]{"Cash", "UPI", "Card", "Wallet"});
        gbc.gridx = 1;
        panel.add(paymentMethodCombo, gbc);
        
        // Pay Button
        JButton payButton = new JButton("Pay Now");
        payButton.setBackground(new Color(255, 105, 180));
        payButton.setForeground(Color.WHITE);
        payButton.setFont(new Font("Arial", Font.BOLD, 14));
        payButton.addActionListener(e -> processPayment());
        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        panel.add(payButton, gbc);
        
        add(panel);
    }
    
    private void processPayment() {
        String method = (String) paymentMethodCombo.getSelectedItem();
        String paymentMethod = method.toLowerCase();
        
        Payment payment = new Payment(rideId, amount, paymentMethod);
        
        if (paymentDAO.processPayment(payment)) {
            JOptionPane.showMessageDialog(this, 
                "Payment successful!\nTransaction ID: " + payment.getTransactionId());
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Payment failed! Please try again.");
        }
    }
}