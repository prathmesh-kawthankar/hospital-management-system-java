package com.hospital.service;

import com.hospital.dao.PatientDAO;
import com.hospital.model.Patient;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import java.util.Set;

public class PatientService {

    private static final int MAX_NAME_LENGTH = 100;
    private static final int MAX_GENDER_LENGTH = 20;
    private static final int MAX_PHONE_LENGTH = 20;
    private static final int MAX_ADDRESS_LENGTH = 255;
    private static final int MAX_BLOOD_GROUP_LENGTH = 5;
    private static final int MIN_AGE = 0;
    private static final int MAX_AGE = 150;
    private static final Set<String> VALID_BLOOD_GROUPS = Set.of(
        "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"
    );

    private final PatientDAO patientDAO;

    public PatientService() {
        this.patientDAO = new PatientDAO();
    }

    public PatientService(PatientDAO patientDAO) {
        this.patientDAO = patientDAO;
    }

    public int addPatient(Patient patient) throws SQLException {
        validatePatient(patient);
        return patientDAO.addPatient(patient);
    }

    public List<Patient> getAllPatients() throws SQLException {
        return patientDAO.getAllPatients();
    }

    public Patient searchPatientById(int patientId) throws SQLException {
        validatePatientId(patientId);
        return patientDAO.getPatientById(patientId);
    }

    public boolean updatePatient(Patient patient) throws SQLException {
        if (patient == null) {
            throw new IllegalArgumentException("Patient details cannot be null.");
        }
        validatePatientId(patient.getPatientId());
        validatePatient(patient);
        return patientDAO.updatePatient(patient);
    }

    public boolean deletePatient(int patientId) throws SQLException {
        validatePatientId(patientId);

        try {
            return patientDAO.deletePatient(patientId);
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalStateException(
                "Cannot delete patient ID " + patientId + " because related appointments or bills exist.",
                e
            );
        }
    }

    public int getPatientCount() throws SQLException {
        return patientDAO.countPatients();
    }

    private void validatePatientId(int patientId) {
        if (patientId <= 0) {
            throw new IllegalArgumentException("Patient ID must be a positive number.");
        }
    }

    private void validatePatient(Patient patient) {
        if (patient == null) {
            throw new IllegalArgumentException("Patient details cannot be null.");
        }

        // Full name (required, max 100 chars)
        String fullName = trimOrNull(patient.getFullName());
        if (fullName == null) {
            throw new IllegalArgumentException("Full name is required.");
        }
        if (fullName.length() > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException("Full name must be at most " + MAX_NAME_LENGTH + " characters.");
        }
        patient.setFullName(fullName);

        // Age (required, 0 to 150 matching database CHECK constraint)
        if (patient.getAge() < MIN_AGE || patient.getAge() > MAX_AGE) {
            throw new IllegalArgumentException("Age must be between " + MIN_AGE + " and " + MAX_AGE + ".");
        }

        // Gender (required, max 20 chars)
        String gender = trimOrNull(patient.getGender());
        if (gender == null) {
            throw new IllegalArgumentException("Gender is required.");
        }
        if (gender.length() > MAX_GENDER_LENGTH) {
            throw new IllegalArgumentException("Gender must be at most " + MAX_GENDER_LENGTH + " characters.");
        }
        patient.setGender(gender);

        // Phone (required, max 20 chars, valid phone characters with 7 to 15 digits)
        String phone = trimOrNull(patient.getPhone());
        if (phone == null) {
            throw new IllegalArgumentException("Phone number is required.");
        }
        if (phone.length() > MAX_PHONE_LENGTH || !isValidPhone(phone)) {
            throw new IllegalArgumentException(
                "Phone number must contain 7 to 15 digits (optional leading '+', spaces, or hyphens)."
            );
        }
        patient.setPhone(phone);

        // Address (optional, max 255 chars)
        String address = trimOrNull(patient.getAddress());
        if (address != null && address.length() > MAX_ADDRESS_LENGTH) {
            throw new IllegalArgumentException("Address must be at most " + MAX_ADDRESS_LENGTH + " characters.");
        }
        patient.setAddress(address);

        // Blood group (optional, max 5 chars, standard ABO/Rh value)
        String bloodGroup = trimOrNull(patient.getBloodGroup());
        if (bloodGroup != null) {
            bloodGroup = bloodGroup.toUpperCase();
            if (bloodGroup.length() > MAX_BLOOD_GROUP_LENGTH || !VALID_BLOOD_GROUPS.contains(bloodGroup)) {
                throw new IllegalArgumentException(
                    "Blood group must be one of: A+, A-, B+, B-, AB+, AB-, O+, O- (or left blank)."
                );
            }
        }
        patient.setBloodGroup(bloodGroup);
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
