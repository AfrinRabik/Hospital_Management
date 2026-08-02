-- ============================================================
-- Hospital Management System - MySQL Initialization Script
-- Phase 1: Auth, Roles, Departments, Doctors, Patients, Receptionists
-- NOTE: Spring Boot (Hibernate ddl-auto=update) will create/manage
-- these tables automatically on first boot. This script is provided
-- for reference, manual setup, or if you prefer ddl-auto=validate/none.
-- ============================================================

CREATE DATABASE IF NOT EXISTS hms_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE hms_db;

-- ------------------------------------------------------------
-- users: base account for all 4 roles (ADMIN, RECEPTIONIST, DOCTOR, PATIENT)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    phone_number VARCHAR(20),
    password VARCHAR(255) NOT NULL,
    role ENUM('ADMIN', 'RECEPTIONIST', 'DOCTOR', 'PATIENT') NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    account_locked BOOLEAN NOT NULL DEFAULT FALSE,
    profile_image_url VARCHAR(500),
    reset_password_token VARCHAR(255),
    reset_password_token_expiry DATETIME,
    created_at DATETIME NOT NULL,
    updated_at DATETIME,
    INDEX idx_users_email (email),
    INDEX idx_users_role (role)
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- departments
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS departments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE,
    description VARCHAR(500),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at DATETIME NOT NULL,
    updated_at DATETIME
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- doctors: 1:1 with users
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS doctors (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    department_id BIGINT NOT NULL,
    specialization VARCHAR(150),
    qualification VARCHAR(100),
    experience_years INT,
    consultation_fee DECIMAL(10,2),
    license_number VARCHAR(50),
    available BOOLEAN NOT NULL DEFAULT TRUE,
    bio VARCHAR(1000),
    created_at DATETIME NOT NULL,
    updated_at DATETIME,
    CONSTRAINT fk_doctors_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_doctors_department FOREIGN KEY (department_id) REFERENCES departments(id),
    INDEX idx_doctors_department (department_id)
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- patients: 1:1 with users
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS patients (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    date_of_birth DATE,
    gender VARCHAR(10),
    blood_group VARCHAR(5),
    height_cm DOUBLE,
    weight_kg DOUBLE,
    allergies VARCHAR(1000),
    existing_conditions VARCHAR(1000),
    address VARCHAR(300),
    emergency_contact_name VARCHAR(100),
    emergency_contact_phone VARCHAR(20),
    created_at DATETIME NOT NULL,
    updated_at DATETIME,
    CONSTRAINT fk_patients_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- receptionists: 1:1 with users
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS receptionists (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    employee_code VARCHAR(50),
    shift VARCHAR(50),
    created_at DATETIME NOT NULL,
    updated_at DATETIME,
    CONSTRAINT fk_receptionists_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ------------------------------------------------------------
-- Seed default departments (idempotent)
-- ------------------------------------------------------------
INSERT IGNORE INTO departments (name, description, active, created_at, updated_at) VALUES
('Cardiology', 'Cardiology department', TRUE, NOW(), NOW()),
('Neurology', 'Neurology department', TRUE, NOW(), NOW()),
('Orthopedics', 'Orthopedics department', TRUE, NOW(), NOW()),
('Pediatrics', 'Pediatrics department', TRUE, NOW(), NOW()),
('ENT', 'ENT department', TRUE, NOW(), NOW()),
('Dermatology', 'Dermatology department', TRUE, NOW(), NOW()),
('Gynecology', 'Gynecology department', TRUE, NOW(), NOW()),
('Oncology', 'Oncology department', TRUE, NOW(), NOW()),
('Urology', 'Urology department', TRUE, NOW(), NOW()),
('Emergency', 'Emergency department', TRUE, NOW(), NOW());

-- ============================================================
-- NOTE: Appointments, MedicalRecords, Prescriptions, Bills,
-- Payments, DoctorAvailability, AuditLogs, and Notifications
-- tables will be added in Phase 2/3/4 of this project, along
-- with their corresponding entities and APIs.
-- ============================================================
