package com.femalecab.models;

import java.sql.Timestamp;

public class Payment {
    private int paymentId;
    private int rideId;
    private double amount;
    private String paymentMethod;
    private String paymentStatus;
    private String transactionId;
    private Timestamp paymentTime;
    
    public Payment() {}
    
    public Payment(int rideId, double amount, String paymentMethod) {
        this.rideId = rideId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = "pending";
    }
    
    public int getPaymentId() { return paymentId; }
    public void setPaymentId(int paymentId) { this.paymentId = paymentId; }
    public int getRideId() { return rideId; }
    public void setRideId(int rideId) { this.rideId = rideId; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
    public Timestamp getPaymentTime() { return paymentTime; }
    public void setPaymentTime(Timestamp paymentTime) { this.paymentTime = paymentTime; }
}