package com.femalecab.models;

import java.sql.Timestamp;

public class Driver {
    private int driverId;
    private String fullName;
    private String email;
    private String phone;
    private String password;
    private String address;
    private String licenseNumber;
    private String licenseImage;
    private String aadharNumber;
    private String aadharImage;
    private String driverPhoto;  // NEW FIELD
    private String vehicleNumber;
    private String vehicleModel;
    private String vehicleColor;
    private String vehicleImage;
    private boolean isVerified;
    private boolean isAvailable;
    private double rating;
    private int totalRides;
    private Timestamp createdAt;
    
    public Driver() {}
    
    public Driver(String fullName, String email, String phone, String password, String address,
                  String licenseNumber, String aadharNumber, String vehicleNumber, 
                  String vehicleModel, String vehicleColor,
                  String licenseImage, String aadharImage, String driverPhoto) {
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.password = password;
        this.address = address;
        this.licenseNumber = licenseNumber;
        this.aadharNumber = aadharNumber;
        this.vehicleNumber = vehicleNumber;
        this.vehicleModel = vehicleModel;
        this.vehicleColor = vehicleColor;
        this.licenseImage = licenseImage;
        this.aadharImage = aadharImage;
        this.driverPhoto = driverPhoto;  // NEW
        this.isVerified = false;
        this.isAvailable = true;
        this.rating = 0;
        this.totalRides = 0;
    }
    
    // Getters and Setters
    public int getDriverId() { return driverId; }
    public void setDriverId(int driverId) { this.driverId = driverId; }
    
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    
    public String getLicenseNumber() { return licenseNumber; }
    public void setLicenseNumber(String licenseNumber) { this.licenseNumber = licenseNumber; }
    
    public String getLicenseImage() { return licenseImage; }
    public void setLicenseImage(String licenseImage) { this.licenseImage = licenseImage; }
    
    public String getAadharNumber() { return aadharNumber; }
    public void setAadharNumber(String aadharNumber) { this.aadharNumber = aadharNumber; }
    
    public String getAadharImage() { return aadharImage; }
    public void setAadharImage(String aadharImage) { this.aadharImage = aadharImage; }
    
    public String getDriverPhoto() { return driverPhoto; }  // NEW
    public void setDriverPhoto(String driverPhoto) { this.driverPhoto = driverPhoto; }  // NEW
    
    public String getVehicleNumber() { return vehicleNumber; }
    public void setVehicleNumber(String vehicleNumber) { this.vehicleNumber = vehicleNumber; }
    
    public String getVehicleModel() { return vehicleModel; }
    public void setVehicleModel(String vehicleModel) { this.vehicleModel = vehicleModel; }
    
    public String getVehicleColor() { return vehicleColor; }
    public void setVehicleColor(String vehicleColor) { this.vehicleColor = vehicleColor; }
    
    public String getVehicleImage() { return vehicleImage; }
    public void setVehicleImage(String vehicleImage) { this.vehicleImage = vehicleImage; }
    
    public boolean isVerified() { return isVerified; }
    public void setVerified(boolean verified) { isVerified = verified; }
    
    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean available) { isAvailable = available; }
    
    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }
    
    public int getTotalRides() { return totalRides; }
    public void setTotalRides(int totalRides) { this.totalRides = totalRides; }
    
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}