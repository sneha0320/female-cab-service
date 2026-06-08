package com.femalecab.dao;

import com.femalecab.database.DatabaseConnection;
import com.femalecab.models.Driver;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DriverDAO {
    
    public boolean registerDriver(Driver driver) {
    String sql = "INSERT INTO drivers (full_name, email, phone, password, address, " +
                 "license_number, aadhar_number, vehicle_number, vehicle_model, vehicle_color, " +
                 "license_image, aadhar_image, driver_photo) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        
        pstmt.setString(1, driver.getFullName());
        pstmt.setString(2, driver.getEmail());
        pstmt.setString(3, driver.getPhone());
        pstmt.setString(4, driver.getPassword());
        pstmt.setString(5, driver.getAddress());
        pstmt.setString(6, driver.getLicenseNumber());
        pstmt.setString(7, driver.getAadharNumber());
        pstmt.setString(8, driver.getVehicleNumber());
        pstmt.setString(9, driver.getVehicleModel());
        pstmt.setString(10, driver.getVehicleColor());
        pstmt.setString(11, driver.getLicenseImage());
        pstmt.setString(12, driver.getAadharImage());
        pstmt.setString(13, driver.getDriverPhoto());  // NEW
        
        int rowsAffected = pstmt.executeUpdate();
        return rowsAffected > 0;
        
    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}
    
   public Driver loginDriver(String email, String password) {
    String sql = "SELECT * FROM drivers WHERE email = ? AND password = ?";
    
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {
        
        pstmt.setString(1, email);
        pstmt.setString(2, password);
        
        ResultSet rs = pstmt.executeQuery();
        
        if (rs.next()) {
            Driver driver = new Driver();
            driver.setDriverId(rs.getInt("driver_id"));
            driver.setFullName(rs.getString("full_name"));
            driver.setEmail(rs.getString("email"));
            driver.setPhone(rs.getString("phone"));
            driver.setAddress(rs.getString("address"));
            driver.setLicenseNumber(rs.getString("license_number"));
            driver.setLicenseImage(rs.getString("license_image"));
            driver.setAadharNumber(rs.getString("aadhar_number"));
            driver.setAadharImage(rs.getString("aadhar_image"));
            driver.setDriverPhoto(rs.getString("driver_photo"));  // NEW
            driver.setVehicleNumber(rs.getString("vehicle_number"));
            driver.setVehicleModel(rs.getString("vehicle_model"));
            driver.setVehicleColor(rs.getString("vehicle_color"));
            driver.setVerified(rs.getBoolean("is_verified"));
            driver.setAvailable(rs.getBoolean("is_available"));
            driver.setRating(rs.getDouble("rating"));
            driver.setTotalRides(rs.getInt("total_rides"));
            driver.setCreatedAt(rs.getTimestamp("created_at"));
            return driver;
        }
        
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return null;
}
    
    public List<Driver> getAllAvailableDrivers() {
        List<Driver> drivers = new ArrayList<>();
        String sql = "SELECT * FROM drivers WHERE is_available = true AND is_verified = true";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Driver driver = new Driver();
                driver.setDriverId(rs.getInt("driver_id"));
                driver.setFullName(rs.getString("full_name"));
                driver.setEmail(rs.getString("email"));
                driver.setPhone(rs.getString("phone"));
                driver.setVehicleNumber(rs.getString("vehicle_number"));
                driver.setVehicleModel(rs.getString("vehicle_model"));
                driver.setVehicleColor(rs.getString("vehicle_color"));
                driver.setRating(rs.getDouble("rating"));
                driver.setTotalRides(rs.getInt("total_rides"));
                drivers.add(driver);
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return drivers;
    }
    
    public boolean updateDriverAvailability(int driverId, boolean isAvailable) {
        String sql = "UPDATE drivers SET is_available = ? WHERE driver_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setBoolean(1, isAvailable);
            pstmt.setInt(2, driverId);
            
            return pstmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean updateDriverRating(int driverId, double rating) {
        String sql = "UPDATE drivers SET rating = ? WHERE driver_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setDouble(1, rating);
            pstmt.setInt(2, driverId);
            
            return pstmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
public List<Driver> getAllPendingDrivers() {
    List<Driver> drivers = new ArrayList<>();
    String sql = "SELECT * FROM drivers WHERE is_verified = false";
    
    try (Connection conn = DatabaseConnection.getConnection();
         Statement stmt = conn.createStatement();
         ResultSet rs = stmt.executeQuery(sql)) {
        
        while (rs.next()) {
            Driver driver = new Driver();
            driver.setDriverId(rs.getInt("driver_id"));
            driver.setFullName(rs.getString("full_name"));
            driver.setEmail(rs.getString("email"));
            driver.setPhone(rs.getString("phone"));
            driver.setAddress(rs.getString("address"));
            driver.setLicenseNumber(rs.getString("license_number"));
            driver.setLicenseImage(rs.getString("license_image"));
            driver.setAadharNumber(rs.getString("aadhar_number"));
            driver.setAadharImage(rs.getString("aadhar_image"));
            driver.setDriverPhoto(rs.getString("driver_photo"));  // NEW - Get driver photo
            driver.setVehicleNumber(rs.getString("vehicle_number"));
            driver.setVehicleModel(rs.getString("vehicle_model"));
            driver.setVehicleColor(rs.getString("vehicle_color"));
            driver.setVerified(rs.getBoolean("is_verified"));
            drivers.add(driver);
        }
        
    } catch (SQLException e) {
        e.printStackTrace();
    }
    return drivers;
}
    
    public boolean verifyDriver(int driverId) {
        String sql = "UPDATE drivers SET is_verified = true WHERE driver_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, driverId);
            return pstmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
public Driver getDriverById(int driverId) {
    String sql = "SELECT * FROM drivers WHERE driver_id = ?";
    Connection conn = null;
    PreparedStatement pstmt = null;
    ResultSet rs = null;
    
    try {
        conn = DatabaseConnection.getConnection();
        pstmt = conn.prepareStatement(sql);
        pstmt.setInt(1, driverId);
        rs = pstmt.executeQuery();
        
        if (rs.next()) {
            Driver driver = new Driver();
            driver.setDriverId(rs.getInt("driver_id"));
            driver.setFullName(rs.getString("full_name"));
            driver.setEmail(rs.getString("email"));
            driver.setPhone(rs.getString("phone"));
            driver.setAddress(rs.getString("address"));
            driver.setLicenseNumber(rs.getString("license_number"));
            driver.setLicenseImage(rs.getString("license_image"));
            driver.setAadharNumber(rs.getString("aadhar_number"));
            driver.setAadharImage(rs.getString("aadhar_image"));
            driver.setDriverPhoto(rs.getString("driver_photo"));
            driver.setVehicleNumber(rs.getString("vehicle_number"));
            driver.setVehicleModel(rs.getString("vehicle_model"));
            driver.setVehicleColor(rs.getString("vehicle_color"));
            driver.setVerified(rs.getBoolean("is_verified"));
            driver.setAvailable(rs.getBoolean("is_available"));
            driver.setRating(rs.getDouble("rating"));
            driver.setTotalRides(rs.getInt("total_rides"));
            driver.setCreatedAt(rs.getTimestamp("created_at"));
            return driver;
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
    public double getTotalEarnings() {
    String sql = "SELECT COALESCE(SUM(r.fare), 0) FROM rides r WHERE r.ride_status = 'completed'";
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
    
public List<Driver> getAllDrivers() {
    List<Driver> drivers = new ArrayList<>();
    String sql = "SELECT * FROM drivers ORDER BY driver_id DESC";
    Connection conn = null;
    Statement stmt = null;
    ResultSet rs = null;
    
    try {
        conn = DatabaseConnection.getConnection();
        stmt = conn.createStatement();
        rs = stmt.executeQuery(sql);
        
        while (rs.next()) {
            Driver driver = new Driver();
            driver.setDriverId(rs.getInt("driver_id"));
            driver.setFullName(rs.getString("full_name"));
            driver.setEmail(rs.getString("email"));
            driver.setPhone(rs.getString("phone"));
            driver.setAddress(rs.getString("address"));
            driver.setLicenseNumber(rs.getString("license_number"));
            driver.setLicenseImage(rs.getString("license_image"));
            driver.setAadharNumber(rs.getString("aadhar_number"));
            driver.setAadharImage(rs.getString("aadhar_image"));
            driver.setDriverPhoto(rs.getString("driver_photo"));  // NEW - Get driver photo
            driver.setVehicleNumber(rs.getString("vehicle_number"));
            driver.setVehicleModel(rs.getString("vehicle_model"));
            driver.setVehicleColor(rs.getString("vehicle_color"));
            driver.setVerified(rs.getBoolean("is_verified"));
            driver.setAvailable(rs.getBoolean("is_available"));
            driver.setRating(rs.getDouble("rating"));
            driver.setTotalRides(rs.getInt("total_rides"));
            driver.setCreatedAt(rs.getTimestamp("created_at"));
            drivers.add(driver);
        }
    } catch (SQLException e) {
        e.printStackTrace();
    } finally {
        try { if (rs != null) rs.close(); } catch (SQLException e) {}
        try { if (stmt != null) stmt.close(); } catch (SQLException e) {}
        try { if (conn != null) DatabaseConnection.closeConnection(conn); } catch (Exception e) {}
    }
    return drivers;
}
    public int getCompletedRidesCount(int driverId) {
    String sql = "SELECT COUNT(*) FROM rides WHERE driver_id = ? AND ride_status = 'completed'";
    Connection conn = null;
    PreparedStatement pstmt = null;
    ResultSet rs = null;
    
    try {
        conn = DatabaseConnection.getConnection();
        pstmt = conn.prepareStatement(sql);
        pstmt.setInt(1, driverId);
        rs = pstmt.executeQuery();
        
        if (rs.next()) {
            return rs.getInt(1);
        }
    } catch (SQLException e) {
        e.printStackTrace();
    } finally {
        try { if (rs != null) rs.close(); } catch (SQLException e) {}
        try { if (pstmt != null) pstmt.close(); } catch (SQLException e) {}
        try { if (conn != null) DatabaseConnection.closeConnection(conn); } catch (Exception e) {}
    }
    return 0;
}
    public boolean updateDriverProfile(int driverId, String name, String email, String phone, String address,
                                   String licenseNumber, String aadharNumber, String vehicleNumber,
                                   String vehicleModel, String vehicleColor, String password) {
    StringBuilder sql = new StringBuilder("UPDATE drivers SET full_name = ?, email = ?, phone = ?, address = ?, ");
    sql.append("license_number = ?, aadhar_number = ?, vehicle_number = ?, vehicle_model = ?, vehicle_color = ?");
    
    if (password != null && !password.isEmpty()) {
        sql.append(", password = ?");
    }
    sql.append(" WHERE driver_id = ?");
    
    Connection conn = null;
    PreparedStatement pstmt = null;
    
    try {
        conn = DatabaseConnection.getConnection();
        pstmt = conn.prepareStatement(sql.toString());
        
        pstmt.setString(1, name);
        pstmt.setString(2, email);
        pstmt.setString(3, phone);
        pstmt.setString(4, address);
        pstmt.setString(5, licenseNumber);
        pstmt.setString(6, aadharNumber);
        pstmt.setString(7, vehicleNumber);
        pstmt.setString(8, vehicleModel);
        pstmt.setString(9, vehicleColor);
        
        if (password != null && !password.isEmpty()) {
            pstmt.setString(10, password);
            pstmt.setInt(11, driverId);
        } else {
            pstmt.setInt(10, driverId);
        }
        
        return pstmt.executeUpdate() > 0;
    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    } finally {
        try { if (pstmt != null) pstmt.close(); } catch (SQLException e) {}
        try { if (conn != null) DatabaseConnection.closeConnection(conn); } catch (Exception e) {}
    }
}
    
    public boolean deleteDriver(int driverId) {
        String sql = "DELETE FROM drivers WHERE driver_id = ?";
        Connection conn = null;
        PreparedStatement pstmt = null;
        
        try {
            conn = DatabaseConnection.getConnection();
            pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, driverId);
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            try { if (pstmt != null) pstmt.close(); } catch (SQLException e) {}
            try { if (conn != null) DatabaseConnection.closeConnection(conn); } catch (Exception e) {}
        }
    }
}