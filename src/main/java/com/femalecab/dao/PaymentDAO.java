package com.femalecab.dao;

import com.femalecab.database.DatabaseConnection;
import com.femalecab.models.Payment;
import java.sql.*;
import java.util.UUID;

public class PaymentDAO {
    
    /**
     * Process payment for a ride
     * @param payment Payment object containing ride details
     * @return true if payment successful, false otherwise
     */
    public boolean processPayment(Payment payment) {
        String sql = "INSERT INTO payments (ride_id, amount, payment_method, payment_status, transaction_id, payment_time) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            // Generate unique transaction ID
            String transactionId = generateTransactionId();
            payment.setTransactionId(transactionId);
            payment.setPaymentStatus("completed");
            payment.setPaymentTime(new Timestamp(System.currentTimeMillis()));
            
            pstmt.setInt(1, payment.getRideId());
            pstmt.setDouble(2, payment.getAmount());
            pstmt.setString(3, payment.getPaymentMethod());
            pstmt.setString(4, payment.getPaymentStatus());
            pstmt.setString(5, payment.getTransactionId());
            pstmt.setTimestamp(6, payment.getPaymentTime());
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                // Update ride status to completed if payment is successful
                updateRidePaymentStatus(payment.getRideId());
                return true;
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Error processing payment: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Process cash payment (no transaction ID needed)
     * @param rideId Ride ID
     * @param amount Amount to pay
     * @param paymentMethod Payment method (cash)
     * @return true if payment successful
     */
    public boolean processCashPayment(int rideId, double amount, String paymentMethod) {
        String sql = "INSERT INTO payments (ride_id, amount, payment_method, payment_status, transaction_id, payment_time) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            String transactionId = "CASH_" + System.currentTimeMillis();
            
            pstmt.setInt(1, rideId);
            pstmt.setDouble(2, amount);
            pstmt.setString(3, paymentMethod);
            pstmt.setString(4, "completed");
            pstmt.setString(5, transactionId);
            pstmt.setTimestamp(6, new Timestamp(System.currentTimeMillis()));
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                updateRidePaymentStatus(rideId);
                return true;
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    /**
     * Get payment details by ride ID
     * @param rideId Ride ID
     * @return Payment object if found, null otherwise
     */
    public Payment getPaymentByRideId(int rideId) {
        String sql = "SELECT * FROM payments WHERE ride_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, rideId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                Payment payment = new Payment();
                payment.setPaymentId(rs.getInt("payment_id"));
                payment.setRideId(rs.getInt("ride_id"));
                payment.setAmount(rs.getDouble("amount"));
                payment.setPaymentMethod(rs.getString("payment_method"));
                payment.setPaymentStatus(rs.getString("payment_status"));
                payment.setTransactionId(rs.getString("transaction_id"));
                payment.setPaymentTime(rs.getTimestamp("payment_time"));
                return payment;
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    /**
     * Get payment by transaction ID
     * @param transactionId Transaction ID
     * @return Payment object if found, null otherwise
     */
    public Payment getPaymentByTransactionId(String transactionId) {
        String sql = "SELECT * FROM payments WHERE transaction_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, transactionId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                Payment payment = new Payment();
                payment.setPaymentId(rs.getInt("payment_id"));
                payment.setRideId(rs.getInt("ride_id"));
                payment.setAmount(rs.getDouble("amount"));
                payment.setPaymentMethod(rs.getString("payment_method"));
                payment.setPaymentStatus(rs.getString("payment_status"));
                payment.setTransactionId(rs.getString("transaction_id"));
                payment.setPaymentTime(rs.getTimestamp("payment_time"));
                return payment;
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    /**
     * Update ride status after successful payment
     * @param rideId Ride ID
     */
    private void updateRidePaymentStatus(int rideId) {
        String sql = "UPDATE rides SET ride_status = 'completed' WHERE ride_id = ? AND ride_status = 'accepted'";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, rideId);
            pstmt.executeUpdate();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Generate unique transaction ID
     * @return Unique transaction ID
     */
    private String generateTransactionId() {
        return "TXN" + System.currentTimeMillis() + 
               UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
    
    /**
     * Get total earnings for a driver
     * @param driverId Driver ID
     * @return Total earnings amount
     */
    public double getDriverEarnings(int driverId) {
        String sql = "SELECT SUM(p.amount) as total FROM payments p " +
                     "INNER JOIN rides r ON p.ride_id = r.ride_id " +
                     "WHERE r.driver_id = ? AND p.payment_status = 'completed'";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, driverId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getDouble("total");
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }
    
    /**
     * Get total earnings for a specific time period
     * @param driverId Driver ID
     * @param startDate Start date
     * @param endDate End date
     * @return Total earnings for the period
     */
    public double getDriverEarningsByDate(int driverId, Date startDate, Date endDate) {
        String sql = "SELECT SUM(p.amount) as total FROM payments p " +
                     "INNER JOIN rides r ON p.ride_id = r.ride_id " +
                     "WHERE r.driver_id = ? AND p.payment_status = 'completed' " +
                     "AND p.payment_time BETWEEN ? AND ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, driverId);
            pstmt.setDate(2, startDate);
            pstmt.setDate(3, endDate);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getDouble("total");
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }
    
    /**
     * Get total revenue for admin
     * @return Total revenue from all completed payments
     */
    public double getTotalRevenue() {
        String sql = "SELECT SUM(amount) as total FROM payments WHERE payment_status = 'completed'";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                return rs.getDouble("total");
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }
    
    /**
     * Get payment statistics
     * @return Array with [total_payments, total_amount, avg_amount]
     */
    public Object[] getPaymentStatistics() {
        String sql = "SELECT COUNT(*) as count, SUM(amount) as total, AVG(amount) as avg " +
                     "FROM payments WHERE payment_status = 'completed'";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                return new Object[]{
                    rs.getLong("count"),
                    rs.getDouble("total"),
                    rs.getDouble("avg")
                };
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new Object[]{0L, 0.0, 0.0};
    }
    
    /**
     * Refund payment (for cancelled rides)
     * @param rideId Ride ID
     * @return true if refund successful
     */
    public boolean refundPayment(int rideId) {
        String sql = "UPDATE payments SET payment_status = 'refunded' WHERE ride_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, rideId);
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                // Update ride status to cancelled
                String updateRideSql = "UPDATE rides SET ride_status = 'cancelled' WHERE ride_id = ?";
                PreparedStatement pstmt2 = conn.prepareStatement(updateRideSql);
                pstmt2.setInt(1, rideId);
                pstmt2.executeUpdate();
                pstmt2.close();
                return true;
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    /**
     * Check if payment exists for a ride
     * @param rideId Ride ID
     * @return true if payment exists
     */
    public boolean isPaymentExists(int rideId) {
        String sql = "SELECT COUNT(*) FROM payments WHERE ride_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, rideId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    /**
     * Get all payments for a specific passenger
     * @param passengerId Passenger ID
     * @return ResultSet with payment history
     */
    public ResultSet getPassengerPaymentHistory(int passengerId) {
        String sql = "SELECT p.*, r.pickup_location, r.drop_location, r.ride_status " +
                     "FROM payments p " +
                     "INNER JOIN rides r ON p.ride_id = r.ride_id " +
                     "WHERE r.passenger_id = ? " +
                     "ORDER BY p.payment_time DESC";
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, passengerId);
            return pstmt.executeQuery();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}