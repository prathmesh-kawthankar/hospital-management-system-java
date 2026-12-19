-- Hospital Management System - Fictional Sample Data (MySQL 8.x)
-- NOTE: For academic demonstration only. All names, addresses, and phone numbers are fictional.
-- Run this script ONCE on a newly created, empty database after running schema.sql.

USE hospital_management_system;

-- Fictional doctors (doctor_id: 1, 2, 3)
INSERT INTO doctors (full_name, specialization, phone, consultation_fee) VALUES
    ('Dr. Aarav Mehta', 'Cardiology', '9100000001', 800.00),
    ('Dr. Priya Nair', 'Pediatrics', '9100000002', 600.00),
    ('Dr. Vikram Deshmukh', 'Orthopedics', '9100000003', 750.00);

-- Fictional patients (patient_id: 1, 2, 3, 4)
INSERT INTO patients (full_name, age, gender, phone, address, blood_group) VALUES
    ('Rohan Kulkarni', 34, 'Male', '9000000001', '12 Sample Lane, Pune', 'O+'),
    ('Ananya Sharma', 28, 'Female', '9000000002', '45 Demo Avenue, Mumbai', 'A+'),
    ('Kabir Verma', 9, 'Male', '9000000003', '78 Example Road, Nashik', 'B+'),
    ('Meera Joshi', 52, 'Female', '9000000004', NULL, NULL);

-- Fictional appointments linking existing patients and doctors
-- Patient 1 -> Doctor 1 (800.00), Patient 2 -> Doctor 3 (750.00),
-- Patient 3 -> Doctor 2 (600.00), Patient 4 -> Doctor 1 (800.00)
INSERT INTO appointments (patient_id, doctor_id, appointment_date, appointment_time, status) VALUES
    (1, 1, '2026-12-20', '10:00:00', 'BOOKED'),
    (2, 3, '2026-12-18', '11:30:00', 'COMPLETED'),
    (3, 2, '2026-12-19', '09:15:00', 'COMPLETED'),
    (4, 1, '2026-12-21', '14:00:00', 'CANCELLED');

-- Fictional bills linked to existing patients
-- total_amount = consultation_fee + additional_charges
INSERT INTO bills (patient_id, consultation_fee, additional_charges, total_amount, bill_date) VALUES
    (2, 750.00, 250.00, 1000.00, '2026-12-18'),
    (3, 600.00, 0.00, 600.00, '2026-12-19'),
    (1, 800.00, 150.00, 950.00, '2026-12-20');
