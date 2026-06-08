// SessionManager.java
package com.femalecab.utils;

public class SessionManager {
    private static SessionManager instance;
    private int userId;
    private int driverId;
    private String userType; // "passenger", "driver", "admin"
    private String userName;
    private String email;
    
    private SessionManager() {}
    
    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }
    
    public void setPassengerSession(int userId, String userName, String email) {
        this.userId = userId;
        this.userType = "passenger";
        this.userName = userName;
        this.email = email;
        this.driverId = 0;
    }
    
    public void setDriverSession(int driverId, String userName, String email) {
        this.driverId = driverId;
        this.userType = "driver";
        this.userName = userName;
        this.email = email;
        this.userId = 0;
    }
    
    public void setAdminSession(String userName, String email) {
        this.userType = "admin";
        this.userName = userName;
        this.email = email;
        this.userId = 0;
        this.driverId = 0;
    }
    
    public void clearSession() {
        this.userId = 0;
        this.driverId = 0;
        this.userType = null;
        this.userName = null;
        this.email = null;
    }
    
    public int getUserId() { return userId; }
    public int getDriverId() { return driverId; }
    public String getUserType() { return userType; }
    public String getUserName() { return userName; }
    public String getEmail() { return email; }
    
    public boolean isLoggedIn() {
        return userType != null;
    }
    
    public boolean isPassenger() {
        return "passenger".equals(userType);
    }
    
    public boolean isDriver() {
        return "driver".equals(userType);
    }
    
    public boolean isAdmin() {
        return "admin".equals(userType);
    }
}