package com.femalecab.dao;

import com.femalecab.database.DatabaseConnection;
import com.femalecab.models.Feedback;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FeedbackDAO {
    
    public boolean submitFeedback(Feedback feedback) {
        String sql = "INSERT INTO feedback (ride_id, passenger_id, driver_id, rating, comment) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, feedback.getRideId());
            pstmt.setInt(2, feedback.getPassengerId());
            pstmt.setInt(3, feedback.getDriverId());
            pstmt.setInt(4, feedback.getRating());
            pstmt.setString(5, feedback.getComment());
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                // Update driver rating
                updateDriverRating(feedback.getDriverId());
                return true;
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    private void updateDriverRating(int driverId) {
        String sql = "UPDATE drivers SET rating = (SELECT AVG(rating) FROM feedback WHERE driver_id = ?) WHERE driver_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, driverId);
            pstmt.setInt(2, driverId);
            pstmt.executeUpdate();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public List<Feedback> getFeedbacksByDriver(int driverId) {
        List<Feedback> feedbacks = new ArrayList<>();
        String sql = "SELECT * FROM feedback WHERE driver_id = ? ORDER BY created_at DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, driverId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Feedback feedback = new Feedback();
                feedback.setFeedbackId(rs.getInt("feedback_id"));
                feedback.setRideId(rs.getInt("ride_id"));
                feedback.setPassengerId(rs.getInt("passenger_id"));
                feedback.setDriverId(rs.getInt("driver_id"));
                feedback.setRating(rs.getInt("rating"));
                feedback.setComment(rs.getString("comment"));
                feedback.setCreatedAt(rs.getTimestamp("created_at"));
                feedbacks.add(feedback);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return feedbacks;
    }
}