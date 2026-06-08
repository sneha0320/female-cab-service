package com.femalecab.gui;

import com.femalecab.dao.FeedbackDAO;
import com.femalecab.models.Feedback;
import com.femalecab.utils.SessionManager;
import javax.swing.*;

public class FeedbackFrame extends JFrame {
    private JComboBox<Integer> ratingCombo;
    private JTextArea commentArea;
    private JTextField rideIdField;
    private FeedbackDAO feedbackDAO;
    
    public FeedbackFrame() {
        feedbackDAO = new FeedbackDAO();
        
        setTitle("Give Feedback");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        
        initComponents();
    }
    
    private void initComponents() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Ride ID
        JPanel rideIdPanel = new JPanel();
        rideIdPanel.add(new JLabel("Ride ID:"));
        rideIdField = new JTextField(10);
        rideIdPanel.add(rideIdField);
        panel.add(rideIdPanel);
        
        // Rating
        JPanel ratingPanel = new JPanel();
        ratingPanel.add(new JLabel("Rating:"));
        Integer[] ratings = {1, 2, 3, 4, 5};
        ratingCombo = new JComboBox<>(ratings);
        ratingPanel.add(ratingCombo);
        panel.add(ratingPanel);
        
        // Comment
        JPanel commentPanel = new JPanel();
        commentPanel.add(new JLabel("Comment:"));
        commentArea = new JTextArea(5, 30);
        commentArea.setLineWrap(true);
        JScrollPane scrollPane = new JScrollPane(commentArea);
        commentPanel.add(scrollPane);
        panel.add(commentPanel);
        
        // Submit Button
        JButton submitButton = new JButton("Submit Feedback");
        submitButton.addActionListener(e -> submitFeedback());
        panel.add(submitButton);
        
        add(panel);
    }
    
    private void submitFeedback() {
        try {
            int rideId = Integer.parseInt(rideIdField.getText());
            int rating = (int) ratingCombo.getSelectedItem();
            String comment = commentArea.getText();
            int passengerId = SessionManager.getInstance().getUserId();
            
            // In a real app, you'd need to get driverId from the ride
            // For demo, we'll use a placeholder
            int driverId = 1;
            
            Feedback feedback = new Feedback(rideId, passengerId, driverId, rating, comment);
            
            if (feedbackDAO.submitFeedback(feedback)) {
                JOptionPane.showMessageDialog(this, "Thank you for your feedback!");
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to submit feedback!");
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter valid Ride ID!");
        }
    }
}