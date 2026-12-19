-- Hospital Management System - Database Schema (MySQL 8.x)
-- Fictional academic project schema following PROJECT_PLAN.md

CREATE DATABASE IF NOT EXISTS hospital_management_system
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

USE hospital_management_system;

-- 1. Patients table
CREATE TABLE IF NOT EXISTS patients (
    patient_id INT AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    age INT NOT NULL,
    gender VARCHAR(20) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    address VARCHAR(255) NULL,
    blood_group VARCHAR(5) NULL,
    CONSTRAINT pk_patients PRIMARY KEY (patient_id),
    CONSTRAINT chk_patients_age CHECK (age >= 0 AND age <= 150)
) ENGINE=InnoDB;

-- 2. Doctors table
CREATE TABLE IF NOT EXISTS doctors (
    doctor_id INT AUTO_INCREMENT,
    full_name VARCHAR(100) NOT NULL,
    specialization VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    consultation_fee DECIMAL(10, 2) NOT NULL,
    CONSTRAINT pk_doctors PRIMARY KEY (doctor_id),
    CONSTRAINT chk_doctors_fee CHECK (consultation_fee >= 0)
) ENGINE=InnoDB;

-- 3. Appointments table
CREATE TABLE IF NOT EXISTS appointments (
    appointment_id INT AUTO_INCREMENT,
    patient_id INT NOT NULL,
    doctor_id INT NOT NULL,
    appointment_date DATE NOT NULL,
    appointment_time TIME NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'BOOKED',
    CONSTRAINT pk_appointments PRIMARY KEY (appointment_id),
    CONSTRAINT fk_appointments_patient FOREIGN KEY (patient_id)
        REFERENCES patients (patient_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT fk_appointments_doctor FOREIGN KEY (doctor_id)
        REFERENCES doctors (doctor_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT chk_appointments_status CHECK (status IN ('BOOKED', 'COMPLETED', 'CANCELLED'))
) ENGINE=InnoDB;

-- 4. Bills table
CREATE TABLE IF NOT EXISTS bills (
    bill_id INT AUTO_INCREMENT,
    patient_id INT NOT NULL,
    consultation_fee DECIMAL(10, 2) NOT NULL,
    additional_charges DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
    total_amount DECIMAL(10, 2) NOT NULL,
    bill_date DATE NOT NULL,
    CONSTRAINT pk_bills PRIMARY KEY (bill_id),
    CONSTRAINT fk_bills_patient FOREIGN KEY (patient_id)
        REFERENCES patients (patient_id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
    CONSTRAINT chk_bills_consultation_fee CHECK (consultation_fee >= 0),
    CONSTRAINT chk_bills_additional_charges CHECK (additional_charges >= 0),
    CONSTRAINT chk_bills_total_amount CHECK (total_amount >= 0)
) ENGINE=InnoDB;
