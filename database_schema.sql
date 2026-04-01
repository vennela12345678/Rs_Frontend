CREATE DATABASE IF NOT EXISTS animal_medicines;
USE animal_medicines;

-- ==========================================================
-- 1. Register Table (For Farmers)
-- ==========================================================
CREATE TABLE IF NOT EXISTS register (
    id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    farm_name VARCHAR(255),
    phone_number VARCHAR(50),
    role VARCHAR(50) DEFAULT 'farmer',
    otp VARCHAR(10),
    otp_expiry DATETIME
);

-- ==========================================================
-- 2. Admin Users Table
-- ==========================================================
CREATE TABLE IF NOT EXISTS admin_users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(255),
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    phone_number VARCHAR(50),
    organization VARCHAR(255),
    position VARCHAR(255),
    location VARCHAR(255),
    otp VARCHAR(10),
    otp_expiry DATETIME
);

-- Insert a default admin account so you can log in immediately
INSERT INTO admin_users (username, email, password) 
VALUES ('Super Admin', 'admin@example.com', 'admin123')
ON DUPLICATE KEY UPDATE id=id;

-- ==========================================================
-- 3. Animals Table
-- ==========================================================
CREATE TABLE IF NOT EXISTS animals (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    species VARCHAR(100) NOT NULL,
    tag_id VARCHAR(100) NOT NULL,
    animal_name VARCHAR(255),
    dob DATE NOT NULL,
    gender VARCHAR(50) NOT NULL,
    weight_kg VARCHAR(50),
    breed VARCHAR(100),
    FOREIGN KEY (user_id) REFERENCES register(id) ON DELETE CASCADE
);

-- ==========================================================
-- 4. Withdrawal Status Table (Drug Database)
-- Note: Structure matched to your backend (COL 1 to COL 5)
-- ==========================================================
CREATE TABLE IF NOT EXISTS withdrawlstatus (
    id INT AUTO_INCREMENT PRIMARY KEY,
    `COL 1` VARCHAR(100),  -- Species
    `COL 2` VARCHAR(255),  -- Drug Name
    `COL 3` VARCHAR(50),   -- Meat Withdrawal (days or status)
    `COL 4` VARCHAR(50),   -- Milk Withdrawal (days or status)
    `COL 5` VARCHAR(50)    -- Eggs Withdrawal (days or status)
);

-- ==========================================================
-- 5. Treatments Table
-- ==========================================================
CREATE TABLE IF NOT EXISTS treatments (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    animal_tag_id VARCHAR(100) NOT NULL,
    animal_type VARCHAR(100) NOT NULL,
    drug_name VARCHAR(255) NOT NULL,
    dosage VARCHAR(100),
    treatment_date DATE NOT NULL,
    meat_safe_date DATE,
    milk_safe_date DATE,
    egg_safe_date DATE,
    notes TEXT,
    status VARCHAR(50) DEFAULT 'Active',
    FOREIGN KEY (user_id) REFERENCES register(id) ON DELETE CASCADE
);
