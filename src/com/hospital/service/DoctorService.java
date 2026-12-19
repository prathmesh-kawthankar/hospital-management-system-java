package com.hospital.service;

import com.hospital.dao.DoctorDAO;
import com.hospital.model.Doctor;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;

public class DoctorService {

    private static final int MAX_NAME_LENGTH = 100;
    private static final int MAX_SPECIALIZATION_LENGTH = 100;
    private static final int MAX_PHONE_LENGTH = 20;
    private static final BigDecimal MAX_CONSULTATION_FEE = new BigDecimal("99999999.99");

    private final DoctorDAO doctorDAO;

    public DoctorService() {
        this.doctorDAO = new DoctorDAO();
    }

    public DoctorService(DoctorDAO doctorDAO) {
        this.doctorDAO = doctorDAO;
    }

    public int addDoctor(Doctor doctor) throws SQLException {
        validateDoctor(doctor);
        return doctorDAO.addDoctor(doctor);
    }

    public List<Doctor> getAllDoctors() throws SQLException {
        return doctorDAO.getAllDoctors();
    }

    public Doctor searchDoctorById(int doctorId) throws SQLException {
        validateDoctorId(doctorId);
        return doctorDAO.getDoctorById(doctorId);
    }

    public boolean updateDoctor(Doctor doctor) throws SQLException {
        if (doctor == null) {
            throw new IllegalArgumentException("Doctor details cannot be null.");
        }
        validateDoctorId(doctor.getDoctorId());
        validateDoctor(doctor);
        return doctorDAO.updateDoctor(doctor);
    }

    public boolean deleteDoctor(int doctorId) throws SQLException {
        validateDoctorId(doctorId);

        try {
            return doctorDAO.deleteDoctor(doctorId);
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalStateException(
                "Cannot delete doctor ID " + doctorId + " because related appointments exist.",
                e
            );
        }
    }

    public int getDoctorCount() throws SQLException {
        return doctorDAO.countDoctors();
    }

    private void validateDoctorId(int doctorId) {
        if (doctorId <= 0) {
            throw new IllegalArgumentException("Doctor ID must be a positive number.");
        }
    }

    private void validateDoctor(Doctor doctor) {
        if (doctor == null) {
            throw new IllegalArgumentException("Doctor details cannot be null.");
        }

        // Full name (required, max 100 chars)
        String fullName = trimOrNull(doctor.getFullName());
        if (fullName == null) {
            throw new IllegalArgumentException("Full name is required.");
        }
        if (fullName.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException("Full name must be at most " + MAX_NAME_LENGTH + " characters.");
        }
        doctor.setFullName(fullName);

        // Specialization (required, max 100 chars)
        String specialization = trimOrNull(doctor.getSpecialization());
        if (specialization == null) {
            throw new IllegalArgumentException("Specialization is required.");
        }
        if (specialization.length() > MAX_SPECIALIZATION_LENGTH) {
            throw new IllegalArgumentException(
                "Specialization must be at most " + MAX_SPECIALIZATION_LENGTH + " characters."
            );
        }
        doctor.setSpecialization(specialization);

        // Phone (required, max 20 chars, 7 to 15 digits)
        String phone = trimOrNull(doctor.getPhone());
        if (phone == null) {
            throw new IllegalArgumentException("Phone number is required.");
        }
        if (phone.length() > MAX_PHONE_LENGTH || !isValidPhone(phone)) {
            throw new IllegalArgumentException(
                "Phone number must contain 7 to 15 digits (optional leading '+', spaces, or hyphens)."
            );
        }
        doctor.setPhone(phone);

        // Consultation fee (required, non-negative DECIMAL(10, 2))
        BigDecimal fee = doctor.getConsultationFee();
        if (fee == null) {
            throw new IllegalArgumentException("Consultation fee is required.");
        }
        if (fee.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Consultation fee cannot be negative.");
        }
        if (fee.compareTo(MAX_CONSULTATION_FEE) > 0) {
            throw new IllegalArgumentException("Consultation fee cannot exceed " + MAX_CONSULTATION_FEE + ".");
        }
        if (fee.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("Consultation fee can have at most 2 decimal places.");
        }
        doctor.setConsultationFee(fee.setScale(2, RoundingMode.UNNECESSARY));
    }

    private boolean isValidPhone(String phone) {
        if (!phone.matches("\\+?[0-9\\-\\s]+")) {
            return false;
        }
        String digitsOnly = phone.replaceAll("[^0-9]", "");
        return digitsOnly.length() >= 7 && digitsOnly.length() <= 15;
    }

    private String trimOrNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
