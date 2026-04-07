-- Initialize the rental_platform database
-- This file will be executed when MySQL container starts for the first time

-- Create database if it doesn't exist
CREATE DATABASE IF NOT EXISTS rental_platform;

-- Use the database
USE rental_platform;

-- Create user and grant privileges (if not already created by environment variables)
-- CREATE USER IF NOT EXISTS 'rental_user'@'%' IDENTIFIED BY 'rental_password';
-- GRANT ALL PRIVILEGES ON rental_platform.* TO 'rental_user'@'%';
-- FLUSH PRIVILEGES;

-- Set character set
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- Note: Tables will be created automatically by Spring Boot JPA
-- with the configuration: spring.jpa.hibernate.ddl-auto=update

-- Sample data can be added here if needed
-- INSERT INTO users (email, password, role, phone, first_name, last_name) VALUES
-- ('admin@rental.com', '$2a$10$...', 'admin', '+1234567890', 'Admin', 'User');

SET FOREIGN_KEY_CHECKS = 1;
