package com.femalecab.models;

import java.sql.Timestamp;

public class Feedback {
    private int feedbackId;
    private int rideId;
    private int passengerId;
    private int driverId;
    private int rating;
    private String comment;
    private Timestamp createdAt;
    
    public Feedback() {}
    
    public Feedback(int rideId, int passengerId, int driverId, int rating, String comment) {
        this.rideId = rideId;
        this.passengerId = passengerId;
        this.driverId = driverId;
        this.rating = rating;
        this.comment = comment;
    }
    
    public int getFeedbackId() { return feedbackId; }
    public void setFeedbackId(int feedbackId) { this.feedbackId = feedbackId; }
    public int getRideId() { return rideId; }
    public void setRideId(int rideId) { this.rideId = rideId; }
    public int getPassengerId() { return passengerId; }
    public void setPassengerId(int passengerId) { this.passengerId = passengerId; }
    public int getDriverId() { return driverId; }
    public void setDriverId(int driverId) { this.driverId = driverId; }
    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}