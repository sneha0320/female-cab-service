package com.femalecab.dao;

import com.femalecab.database.DatabaseConnection;
import com.femalecab.models.Ride;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RideDAO {
    
    public int createRide(Ride ride) {
        String sql = "INSERT INTO rides (passenger_id, pickup_location, drop_location, fare, ride_status, booking_time, is_scheduled) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setInt(1, ride.getPassengerId());
            pstmt.setString(2, ride.getPickupLocation());
            pstmt.setString(3, ride.getDropLocation());
            pstmt.setDouble(4, ride.getFare());
            pstmt.setString(5, ride.getRideStatus());
            pstmt.setTimestamp(6, ride.getBookingTime());
            pstmt.setBoolean(7, ride.isScheduled());
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }
    
    public boolean acceptRide(int rideId, int driverId) {
        String sql = "UPDATE rides SET driver_id = ?, ride_status = 'accepted' WHERE ride_id = ? AND ride_status = 'pending'";
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, driverId);
            pstmt.setInt(2, rideId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            try { if (pstmt != null) pstmt.close(); } catch (SQLException e) {}
            try { if (conn != null) DatabaseConnection.closeConnection(conn); } catch (Exception e) {}
        }
    }
    
    public boolean startRide(int rideId) {
        String sql = "UPDATE rides SET ride_status = 'started', ride_start_time = ? WHERE ride_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setTimestamp(1, new Timestamp(System.currentTimeMillis()));
            pstmt.setInt(2, rideId);
            
            return pstmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean completeRide(int rideId) {
        Connection conn = null;
        PreparedStatement pstmtRide = null;
        PreparedStatement pstmtPayment = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            
            // First, get the fare for this ride
            String getFareSql = "SELECT fare FROM rides WHERE ride_id = ?";
            pstmtRide = conn.prepareStatement(getFareSql);
            pstmtRide.setInt(1, rideId);
            rs = pstmtRide.executeQuery();
            
            double fare = 0;
            if (rs.next()) {
                fare = rs.getDouble("fare");
            }
            rs.close();
            pstmtRide.close();
            
            // Update ride status to completed
            String updateRideSql = "UPDATE rides SET ride_status = 'completed', ride_end_time = ? WHERE ride_id = ?";
            pstmtRide = conn.prepareStatement(updateRideSql);
            pstmtRide.setTimestamp(1, new Timestamp(System.currentTimeMillis()));
            pstmtRide.setInt(2, rideId);
            boolean rideUpdated = pstmtRide.executeUpdate() > 0;
            
            // Create payment record if fare > 0
            if (rideUpdated && fare > 0) {
                String insertPaymentSql = "INSERT INTO payments (ride_id, amount, payment_method, payment_status, transaction_id, payment_time) VALUES (?, ?, ?, ?, ?, ?)";
                pstmtPayment = conn.prepareStatement(insertPaymentSql);
                pstmtPayment.setInt(1, rideId);
                pstmtPayment.setDouble(2, fare);
                pstmtPayment.setString(3, "cash");
                pstmtPayment.setString(4, "completed");
                pstmtPayment.setString(5, "TXN" + System.currentTimeMillis() + rideId);
                pstmtPayment.setTimestamp(6, new Timestamp(System.currentTimeMillis()));
                pstmtPayment.executeUpdate();
            }
            
            return rideUpdated;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            try { if (rs != null) rs.close(); } catch (SQLException e) {}
            try { if (pstmtRide != null) pstmtRide.close(); } catch (SQLException e) {}
            try { if (pstmtPayment != null) pstmtPayment.close(); } catch (SQLException e) {}
            try { if (conn != null) DatabaseConnection.closeConnection(conn); } catch (Exception e) {}
        }
    }
    
    public Ride getRideById(int rideId) {
        String sql = "SELECT r.*, u.full_name as passenger_name, u.phone as passenger_phone " +
                     "FROM rides r " +
                     "INNER JOIN users u ON r.passenger_id = u.user_id " +
                     "WHERE r.ride_id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, rideId);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                Ride ride = new Ride();
                ride.setRideId(rs.getInt("ride_id"));
                ride.setPassengerId(rs.getInt("passenger_id"));
                ride.setPassengerName(rs.getString("passenger_name"));
                ride.setPassengerPhone(rs.getString("passenger_phone"));
                int driverId = rs.getInt("driver_id");
                if (!rs.wasNull()) {
                    ride.setDriverId(driverId);
                }
                ride.setPickupLocation(rs.getString("pickup_location"));
                ride.setDropLocation(rs.getString("drop_location"));
                ride.setFare(rs.getDouble("fare"));
                ride.setRideStatus(rs.getString("ride_status"));
                ride.setBookingTime(rs.getTimestamp("booking_time"));
                ride.setRideStartTime(rs.getTimestamp("ride_start_time"));
                ride.setRideEndTime(rs.getTimestamp("ride_end_time"));
                return ride;
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try { if (rs != null) rs.close(); } catch (SQLException e) {}
            try { if (pstmt != null) pstmt.close(); } catch (SQLException e) {}
            try { if (conn != null) DatabaseConnection.closeConnection(conn); } catch (Exception e) {}
        }
        return null;
    }
    
    public List<Ride> getRidesByPassenger(int passengerId) {
        List<Ride> rides = new ArrayList<>();
        String sql = "SELECT * FROM rides WHERE passenger_id = ? ORDER BY booking_time DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, passengerId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Ride ride = new Ride();
                ride.setRideId(rs.getInt("ride_id"));
                ride.setPassengerId(rs.getInt("passenger_id"));
                ride.setPickupLocation(rs.getString("pickup_location"));
                ride.setDropLocation(rs.getString("drop_location"));
                ride.setFare(rs.getDouble("fare"));
                ride.setRideStatus(rs.getString("ride_status"));
                ride.setBookingTime(rs.getTimestamp("booking_time"));
                rides.add(ride);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return rides;
    }
    
    public List<Ride> getRidesByDriver(int driverId) {
        List<Ride> rides = new ArrayList<>();
        String sql = "SELECT * FROM rides WHERE driver_id = ? ORDER BY booking_time DESC";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, driverId);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Ride ride = new Ride();
                ride.setRideId(rs.getInt("ride_id"));
                ride.setPassengerId(rs.getInt("passenger_id"));
                ride.setDriverId(rs.getInt("driver_id"));
                ride.setPickupLocation(rs.getString("pickup_location"));
                ride.setDropLocation(rs.getString("drop_location"));
                ride.setFare(rs.getDouble("fare"));
                ride.setRideStatus(rs.getString("ride_status"));
                ride.setBookingTime(rs.getTimestamp("booking_time"));
                ride.setRideStartTime(rs.getTimestamp("ride_start_time"));
                ride.setRideEndTime(rs.getTimestamp("ride_end_time"));
                rides.add(ride);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try { if (rs != null) rs.close(); } catch (SQLException e) {}
            try { if (pstmt != null) pstmt.close(); } catch (SQLException e) {}
            try { if (conn != null) DatabaseConnection.closeConnection(conn); } catch (Exception e) {}
        }
        return rides;
    }
    
    public List<Ride> getAvailableRides() {
        List<Ride> rides = new ArrayList<>();
        String sql = "SELECT r.*, u.full_name as passenger_name, u.phone as passenger_phone " +
                     "FROM rides r " +
                     "INNER JOIN users u ON r.passenger_id = u.user_id " +
                     "WHERE r.ride_status = 'pending' " +
                     "ORDER BY r.booking_time ASC";
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                Ride ride = new Ride();
                ride.setRideId(rs.getInt("ride_id"));
                ride.setPassengerId(rs.getInt("passenger_id"));
                ride.setPassengerName(rs.getString("passenger_name"));
                ride.setPassengerPhone(rs.getString("passenger_phone"));
                ride.setPickupLocation(rs.getString("pickup_location"));
                ride.setDropLocation(rs.getString("drop_location"));
                ride.setFare(rs.getDouble("fare"));
                ride.setRideStatus(rs.getString("ride_status"));
                ride.setBookingTime(rs.getTimestamp("booking_time"));
                rides.add(ride);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try { if (rs != null) rs.close(); } catch (SQLException e) {}
            try { if (stmt != null) stmt.close(); } catch (SQLException e) {}
            try { if (conn != null) DatabaseConnection.closeConnection(conn); } catch (Exception e) {}
        }
        return rides;
    }
    
    public List<Ride> getPendingRides() {
        return getAvailableRides();
    }
    
    public List<Ride> getActiveRidesByDriver(int driverId) {
        List<Ride> rides = new ArrayList<>();
        String sql = "SELECT r.*, u.full_name as passenger_name, u.phone as passenger_phone " +
                     "FROM rides r " +
                     "INNER JOIN users u ON r.passenger_id = u.user_id " +
                     "WHERE r.driver_id = ? AND r.ride_status IN ('accepted', 'started') " +
                     "ORDER BY r.booking_time DESC";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, driverId);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Ride ride = new Ride();
                ride.setRideId(rs.getInt("ride_id"));
                ride.setPassengerId(rs.getInt("passenger_id"));
                ride.setPassengerName(rs.getString("passenger_name"));
                ride.setPassengerPhone(rs.getString("passenger_phone"));
                ride.setDriverId(rs.getInt("driver_id"));
                ride.setPickupLocation(rs.getString("pickup_location"));
                ride.setDropLocation(rs.getString("drop_location"));
                ride.setFare(rs.getDouble("fare"));
                ride.setRideStatus(rs.getString("ride_status"));
                ride.setBookingTime(rs.getTimestamp("booking_time"));
                rides.add(ride);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try { if (rs != null) rs.close(); } catch (SQLException e) {}
            try { if (pstmt != null) pstmt.close(); } catch (SQLException e) {}
            try { if (conn != null) DatabaseConnection.closeConnection(conn); } catch (Exception e) {}
        }
        return rides;
    }
    
    public double getTotalFareByDriver(int driverId) {
        String sql = "SELECT COALESCE(SUM(fare), 0) FROM rides WHERE driver_id = ? AND ride_status = 'completed'";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, driverId);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try { if (rs != null) rs.close(); } catch (SQLException e) {}
            try { if (pstmt != null) pstmt.close(); } catch (SQLException e) {}
            try { if (conn != null) DatabaseConnection.closeConnection(conn); } catch (Exception e) {}
        }
        return 0.0;
    }
    
    // ==================== TIME-BASED EARNINGS METHODS ====================
    
    public double getTodayEarnings(int driverId) {
        String sql = "SELECT COALESCE(SUM(fare), 0) FROM rides WHERE driver_id = ? AND ride_status = 'completed' AND DATE(ride_end_time) = CURDATE()";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, driverId);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try { if (rs != null) rs.close(); } catch (SQLException e) {}
            try { if (pstmt != null) pstmt.close(); } catch (SQLException e) {}
            try { if (conn != null) DatabaseConnection.closeConnection(conn); } catch (Exception e) {}
        }
        return 0.0;
    }
    
    public double getWeekEarnings(int driverId) {
        String sql = "SELECT COALESCE(SUM(fare), 0) FROM rides WHERE driver_id = ? AND ride_status = 'completed' AND YEARWEEK(ride_end_time) = YEARWEEK(CURDATE())";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, driverId);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try { if (rs != null) rs.close(); } catch (SQLException e) {}
            try { if (pstmt != null) pstmt.close(); } catch (SQLException e) {}
            try { if (conn != null) DatabaseConnection.closeConnection(conn); } catch (Exception e) {}
        }
        return 0.0;
    }
    
    public double getMonthEarnings(int driverId) {
        String sql = "SELECT COALESCE(SUM(fare), 0) FROM rides WHERE driver_id = ? AND ride_status = 'completed' AND MONTH(ride_end_time) = MONTH(CURDATE()) AND YEAR(ride_end_time) = YEAR(CURDATE())";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, driverId);
            rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try { if (rs != null) rs.close(); } catch (SQLException e) {}
            try { if (pstmt != null) pstmt.close(); } catch (SQLException e) {}
            try { if (conn != null) DatabaseConnection.closeConnection(conn); } catch (Exception e) {}
        }
        return 0.0;
    }
    
    // ==================== STATISTICS METHODS ====================
    
    public int getTotalRidesCount() {
        String sql = "SELECT COUNT(*) FROM rides";
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try { if (rs != null) rs.close(); } catch (SQLException e) {}
            try { if (stmt != null) stmt.close(); } catch (SQLException e) {}
            try { if (conn != null) DatabaseConnection.closeConnection(conn); } catch (Exception e) {}
        }
        return 0;
    }
    
    public int getCompletedRidesCount() {
        String sql = "SELECT COUNT(*) FROM rides WHERE ride_status = 'completed'";
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try { if (rs != null) rs.close(); } catch (SQLException e) {}
            try { if (stmt != null) stmt.close(); } catch (SQLException e) {}
            try { if (conn != null) DatabaseConnection.closeConnection(conn); } catch (Exception e) {}
        }
        return 0;
    }
    
    public int getCancelledRidesCount() {
        String sql = "SELECT COUNT(*) FROM rides WHERE ride_status = 'cancelled'";
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try { if (rs != null) rs.close(); } catch (SQLException e) {}
            try { if (stmt != null) stmt.close(); } catch (SQLException e) {}
            try { if (conn != null) DatabaseConnection.closeConnection(conn); } catch (Exception e) {}
        }
        return 0;
    }
    
    public double getTotalRevenue() {
        String sql = "SELECT COALESCE(SUM(fare), 0) FROM rides WHERE ride_status = 'completed'";
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try { if (rs != null) rs.close(); } catch (SQLException e) {}
            try { if (stmt != null) stmt.close(); } catch (SQLException e) {}
            try { if (conn != null) DatabaseConnection.closeConnection(conn); } catch (Exception e) {}
        }
        return 0.0;
    }
    
    public double getTotalRevenueFromPayments() {
        String sql = "SELECT COALESCE(SUM(amount), 0) FROM payments WHERE payment_status = 'completed'";
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try { if (rs != null) rs.close(); } catch (SQLException e) {}
            try { if (stmt != null) stmt.close(); } catch (SQLException e) {}
            try { if (conn != null) DatabaseConnection.closeConnection(conn); } catch (Exception e) {}
        }
        return 0.0;
    }
    
    public List<Ride> getAllRides() {
        List<Ride> rides = new ArrayList<>();
        String sql = "SELECT r.*, u.full_name as passenger_name, d.full_name as driver_name " +
                     "FROM rides r " +
                     "LEFT JOIN users u ON r.passenger_id = u.user_id " +
                     "LEFT JOIN drivers d ON r.driver_id = d.driver_id " +
                     "ORDER BY r.booking_time DESC";
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery(sql);
            
            while (rs.next()) {
                Ride ride = new Ride();
                ride.setRideId(rs.getInt("ride_id"));
                ride.setPassengerId(rs.getInt("passenger_id"));
                ride.setPassengerName(rs.getString("passenger_name"));
                ride.setDriverId(rs.getInt("driver_id"));
                ride.setPickupLocation(rs.getString("pickup_location"));
                ride.setDropLocation(rs.getString("drop_location"));
                ride.setFare(rs.getDouble("fare"));
                ride.setRideStatus(rs.getString("ride_status"));
                ride.setBookingTime(rs.getTimestamp("booking_time"));
                ride.setRideStartTime(rs.getTimestamp("ride_start_time"));
                ride.setRideEndTime(rs.getTimestamp("ride_end_time"));
                rides.add(ride);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try { if (rs != null) rs.close(); } catch (SQLException e) {}
            try { if (stmt != null) stmt.close(); } catch (SQLException e) {}
            try { if (conn != null) DatabaseConnection.closeConnection(conn); } catch (Exception e) {}
        }
        return rides;
    }
    
    public List<Ride> getRidesByPassengerWithDetails(int passengerId) {
        List<Ride> rides = new ArrayList<>();
        String sql = "SELECT r.*, d.full_name as driver_name, d.phone as driver_phone, d.vehicle_number " +
                     "FROM rides r " +
                     "LEFT JOIN drivers d ON r.driver_id = d.driver_id " +
                     "WHERE r.passenger_id = ? " +
                     "ORDER BY r.booking_time DESC";
        Connection conn = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, passengerId);
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Ride ride = new Ride();
                ride.setRideId(rs.getInt("ride_id"));
                ride.setPassengerId(rs.getInt("passenger_id"));
                ride.setDriverId(rs.getInt("driver_id"));
                ride.setPickupLocation(rs.getString("pickup_location"));
                ride.setDropLocation(rs.getString("drop_location"));
                ride.setFare(rs.getDouble("fare"));
                ride.setRideStatus(rs.getString("ride_status"));
                ride.setBookingTime(rs.getTimestamp("booking_time"));
                ride.setRideStartTime(rs.getTimestamp("ride_start_time"));
                ride.setRideEndTime(rs.getTimestamp("ride_end_time"));
                rides.add(ride);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try { if (rs != null) rs.close(); } catch (SQLException e) {}
            try { if (pstmt != null) pstmt.close(); } catch (SQLException e) {}
            try { if (conn != null) DatabaseConnection.closeConnection(conn); } catch (Exception e) {}
        }
        return rides;
    }
    
    public boolean cancelRide(int rideId, String reason, String cancelledBy) {
        String sql = "UPDATE rides SET ride_status = 'cancelled', cancellation_reason = ?, cancelled_by = ? WHERE ride_id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, reason);
            pstmt.setString(2, cancelledBy);
            pstmt.setInt(3, rideId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            try { if (pstmt != null) pstmt.close(); } catch (SQLException e) {}
            try { if (conn != null) DatabaseConnection.closeConnection(conn); } catch (Exception e) {}
        }
    }
    
    public void fixExistingCompletedRidePayments() {
        String sql = "INSERT INTO payments (ride_id, amount, payment_method, payment_status, transaction_id, payment_time) " +
                     "SELECT ride_id, fare, 'cash', 'completed', CONCAT('TXN_', ride_id, '_', UNIX_TIMESTAMP()), NOW() " +
                     "FROM rides " +
                     "WHERE ride_status = 'completed' " +
                     "AND ride_id NOT IN (SELECT ride_id FROM payments)";
        Connection conn = null;
        Statement stmt = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            stmt = conn.createStatement();
            int rowsAffected = stmt.executeUpdate(sql);
            System.out.println("Fixed " + rowsAffected + " existing completed rides without payments.");
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try { if (stmt != null) stmt.close(); } catch (SQLException e) {}
            try { if (conn != null) DatabaseConnection.closeConnection(conn); } catch (Exception e) {}
        }
    }
}