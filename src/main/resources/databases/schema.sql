-- Create Database
CREATE DATABASE IF NOT EXISTS female_cab_service;
USE female_cab_service;

-- Users Table (for passengers)
CREATE TABLE users (
    user_id INT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    phone VARCHAR(15) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    address TEXT,
    date_of_birth DATE,
    profile_image VARCHAR(255),
    is_verified BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Drivers Table
CREATE TABLE drivers (
    driver_id INT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    phone VARCHAR(15) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    address TEXT,
    license_number VARCHAR(50) UNIQUE NOT NULL,
    license_image VARCHAR(255),
    aadhar_number VARCHAR(20) UNIQUE NOT NULL,
    aadhar_image VARCHAR(255),
    vehicle_number VARCHAR(20) UNIQUE NOT NULL,
    vehicle_model VARCHAR(50),
    vehicle_color VARCHAR(30),
    vehicle_image VARCHAR(255),
    is_verified BOOLEAN DEFAULT FALSE,
    is_available BOOLEAN DEFAULT TRUE,
    rating DECIMAL(3,2) DEFAULT 0,
    total_rides INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Rides Table
CREATE TABLE rides (
    ride_id INT PRIMARY KEY AUTO_INCREMENT,
    passenger_id INT NOT NULL,
    driver_id INT,
    pickup_location VARCHAR(255) NOT NULL,
    drop_location VARCHAR(255) NOT NULL,
    pickup_latitude DOUBLE,
    pickup_longitude DOUBLE,
    drop_latitude DOUBLE,
    drop_longitude DOUBLE,
    distance_km DECIMAL(10,2),
    fare DECIMAL(10,2),
    ride_status ENUM('pending', 'accepted', 'started', 'completed', 'cancelled', 'no_show') DEFAULT 'pending',
    booking_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    ride_start_time TIMESTAMP NULL,
    ride_end_time TIMESTAMP NULL,
    cancellation_reason VARCHAR(255),
    cancelled_by ENUM('passenger', 'driver', 'system'),
    is_scheduled BOOLEAN DEFAULT FALSE,
    scheduled_time TIMESTAMP NULL,
    FOREIGN KEY (passenger_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (driver_id) REFERENCES drivers(driver_id) ON DELETE SET NULL
);

-- Payments Table
CREATE TABLE payments (
    payment_id INT PRIMARY KEY AUTO_INCREMENT,
    ride_id INT NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    payment_method ENUM('cash', 'upi', 'card', 'wallet') NOT NULL,
    payment_status ENUM('pending', 'completed', 'failed', 'refunded') DEFAULT 'pending',
    transaction_id VARCHAR(100),
    payment_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (ride_id) REFERENCES rides(ride_id) ON DELETE CASCADE
);

-- Feedback Table
CREATE TABLE feedback (
    feedback_id INT PRIMARY KEY AUTO_INCREMENT,
    ride_id INT NOT NULL,
    passenger_id INT NOT NULL,
    driver_id INT NOT NULL,
    rating INT CHECK (rating >= 1 AND rating <= 5),
    comment TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (ride_id) REFERENCES rides(ride_id) ON DELETE CASCADE,
    FOREIGN KEY (passenger_id) REFERENCES users(user_id) ON DELETE CASCADE,
    FOREIGN KEY (driver_id) REFERENCES drivers(driver_id) ON DELETE CASCADE
);

-- Admin Table
CREATE TABLE admin (
    admin_id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    full_name VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Insert Default Admin
INSERT INTO admin (username, password, email, full_name) 
VALUES ('admin', 'admin123', 'admin@female-cab.com', 'System Administrator');

-- Indexes for better performance
CREATE INDEX idx_rides_status ON rides(ride_status);
CREATE INDEX idx_rides_passenger ON rides(passenger_id);
CREATE INDEX idx_rides_driver ON rides(driver_id);
CREATE INDEX idx_drivers_available ON drivers(is_available);
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_drivers_email ON drivers(email);
-- Check current completed rides
SELECT ride_id, fare, ride_status FROM rides WHERE ride_status = 'completed';

-- Update any missing payments for completed rides
INSERT INTO payments (ride_id, amount, payment_method, payment_status, transaction_id, payment_time)
SELECT ride_id, fare, 'cash', 'completed', CONCAT('TXN_', ride_id, '_', NOW()), NOW()
FROM rides 
WHERE ride_status = 'completed' 
AND ride_id NOT IN (SELECT ride_id FROM payments);

-- Verify total revenue
SELECT SUM(amount) as total_revenue FROM payments WHERE payment_status = 'completed';

ALTER TABLE drivers ADD COLUMN driver_photo VARCHAR(255);