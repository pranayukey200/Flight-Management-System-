-- Flight booking schema for simple demo
-- Create the database and tables. Run in MySQL as a privileged user.

CREATE DATABASE IF NOT EXISTS flightapp CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE flightapp;

-- Users table
CREATE TABLE IF NOT EXISTS users (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  email VARCHAR(255) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,
  full_name VARCHAR(255) NOT NULL,
  user_type ENUM('user', 'admin') DEFAULT 'user',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS flights (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  flight_number VARCHAR(32) NOT NULL,
  origin VARCHAR(128) NOT NULL,
  destination VARCHAR(128) NOT NULL,
  departure_time DATETIME NOT NULL,
  arrival_time DATETIME NOT NULL,
  seats_total INT NOT NULL,
  seats_available INT NOT NULL,
  price DECIMAL(10,2) NOT NULL,
  created_by BIGINT,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (created_by) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS bookings (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  flight_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  passenger_name VARCHAR(255) NOT NULL,
  seats INT NOT NULL DEFAULT 1,
  seat_numbers VARCHAR(255) DEFAULT NULL,
  booking_status ENUM('confirmed', 'cancelled') DEFAULT 'confirmed',
  booked_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (flight_id) REFERENCES flights(id) ON DELETE CASCADE,
  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Sample data
-- Insert test users
INSERT INTO users (email, password, full_name, user_type) VALUES
('admin@skybook.com', 'admin123', 'Admin User', 'admin'),
('user@skybook.com', 'user123', 'John Doe', 'user'),
('jane@skybook.com', 'jane123', 'Jane Smith', 'user');

-- Insert sample flights
-- Prices stored in INR (rupees)
INSERT INTO flights (flight_number, origin, destination, departure_time, arrival_time, seats_total, seats_available, price, created_by) VALUES
('FA100', 'New York (JFK)', 'Los Angeles (LAX)', '2026-01-15 08:00:00', '2026-01-15 11:30:00', 200, 200, 29999.00, 1),
('FB200', 'San Francisco (SFO)', 'Chicago (ORD)', '2026-01-20 09:00:00', '2026-01-20 15:30:00', 150, 150, 19950.00, 1),
('FC300', 'Delhi (DEL)', 'Mumbai (BOM)', '2026-02-10 06:00:00', '2026-02-10 07:30:00', 120, 120, 4500.00, 1),
('FD400', 'Bengaluru (BLR)', 'Chennai (MAA)', '2026-02-12 12:00:00', '2026-02-12 13:15:00', 100, 100, 3200.00, 1);

-- Insert sample bookings (optional)
INSERT INTO bookings (flight_id, user_id, passenger_name, seats, seat_numbers, booking_status) VALUES
(1, 2, 'John Doe', 1, 'A1', 'confirmed'),
(2, 3, 'Jane Smith', 2, 'B1,B2', 'confirmed');