package com.hospital.service;

import com.hospital.dao.AppointmentDAO;
import com.hospital.dao.DoctorDAO;
import com.hospital.dao.PatientDAO;
import com.hospital.model.Appointment;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Set;

public class AppointmentService {

    public static final String STATUS_BOOKED = "BOOKED";
    public static final String STATUS_COMPLETED = "COMPLETED";
    public static final String STATUS_CANCELLED = "CANCELLED";

    private static final Set<String> VALID_STATUSES = Set.of(
        STATUS_BOOKED, STATUS_COMPLETED, STATUS_CANCELLED
    );

    private final AppointmentDAO appointmentDAO;
    private final PatientDAO patientDAO;
    private final DoctorDAO doctorDAO;

    public AppointmentService() {
        this.appointmentDAO = new AppointmentDAO();
        this.patientDAO = new PatientDAO();
        this.doctorDAO = new DoctorDAO();
    }

    public AppointmentService(AppointmentDAO appointmentDAO, PatientDAO patientDAO, DoctorDAO doctorDAO) {
        this.appointmentDAO = appointmentDAO;
        this.patientDAO = patientDAO;
        this.doctorDAO = doctorDAO;
    }

    public int bookAppointment(Appointment appointment) throws SQLException {
        validateAppointment(appointment, true);
        verifyPatientAndDoctorExist(appointment.getPatientId(), appointment.getDoctorId());

        try {
            return appointmentDAO.addAppointment(appointment);
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalStateException(
                "Could not book appointment: referenced patient or doctor does not exist, or a constraint failed.",
                e
            );
        }
    }

    public List<Appointment> getAllAppointments() throws SQLException {
        return appointmentDAO.getAllAppointments();
    }

    public Appointment searchAppointmentById(int appointmentId) throws SQLException {
        validatePositiveId(appointmentId, "Appointment ID");
        return appointmentDAO.getAppointmentById(appointmentId);
    }

    public boolean updateAppointment(Appointment appointment) throws SQLException {
        if (appointment == null) {
            throw new IllegalArgumentException("Appointment details cannot be null.");
        }
        validatePositiveId(appointment.getAppointmentId(), "Appointment ID");
        validateAppointment(appointment, false);
        verifyPatientAndDoctorExist(appointment.getPatientId(), appointment.getDoctorId());

        try {
            return appointmentDAO.updateAppointment(appointment);
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalStateException(
                "Could not update appointment: referenced patient or doctor does not exist, or a constraint failed.",
                e
            );
        }
    }

    public boolean updateAppointmentStatus(int appointmentId, String status) throws SQLException {
        validatePositiveId(appointmentId, "Appointment ID");
        String normalizedStatus = normalizeAndValidateStatus(status, false);
        return appointmentDAO.updateAppointmentStatus(appointmentId, normalizedStatus);
    }

    public boolean cancelAppointment(int appointmentId) throws SQLException {
        return updateAppointmentStatus(appointmentId, STATUS_CANCELLED);
    }

    public int getAppointmentCount() throws SQLException {
        return appointmentDAO.countAppointments();
    }

    public static LocalDate parseDate(String dateText) {
        if (dateText == null || dateText.trim().isEmpty()) {
            throw new IllegalArgumentException("Appointment date is required (format: YYYY-MM-DD).");
        }
        try {
            return LocalDate.parse(dateText.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid appointment date. Please use YYYY-MM-DD format.", e);
        }
    }

    public static LocalTime parseTime(String timeText) {
        if (timeText == null || timeText.trim().isEmpty()) {
            throw new IllegalArgumentException("Appointment time is required (format: HH:MM or HH:MM:SS).");
        }
        try {
            return LocalTime.parse(timeText.trim()).withNano(0);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid appointment time. Please use HH:MM or HH:MM:SS format.", e);
        }
    }

    private void validateAppointment(Appointment appointment, boolean defaultStatusToBooked) {
        if (appointment == null) {
            throw new IllegalArgumentException("Appointment details cannot be null.");
        }

        validatePositiveId(appointment.getPatientId(), "Patient ID");
        validatePositiveId(appointment.getDoctorId(), "Doctor ID");

        if (appointment.getAppointmentDate() == null) {
            throw new IllegalArgumentException("Appointment date is required.");
        }

        if (appointment.getAppointmentTime() == null) {
            throw new IllegalArgumentException("Appointment time is required.");
        }
        appointment.setAppointmentTime(appointment.getAppointmentTime().withNano(0));

        String normalizedStatus = normalizeAndValidateStatus(appointment.getStatus(), defaultStatusToBooked);
        appointment.setStatus(normalizedStatus);
    }

    private String normalizeAndValidateStatus(String status, boolean defaultToBooked) {
        if (status == null || status.trim().isEmpty()) {
            if (defaultToBooked) {
                return STATUS_BOOKED;
            }
            throw new IllegalArgumentException(
                "Status is required and must be one of: BOOKED, COMPLETED, CANCELLED."
            );
        }

        String normalized = status.trim().toUpperCase();
        if (!VALID_STATUSES.contains(normalized)) {
            throw new IllegalArgumentException(
                "Invalid status '" + status + "'. Allowed values are: BOOKED, COMPLETED, CANCELLED."
            );
        }
        return normalized;
    }

    private void verifyPatientAndDoctorExist(int patientId, int doctorId) throws SQLException {
        if (patientDAO.getPatientById(patientId) == null) {
            throw new IllegalArgumentException("Patient ID " + patientId + " does not exist.");
        }
        if (doctorDAO.getDoctorById(doctorId) == null) {
            throw new IllegalArgumentException("Doctor ID " + doctorId + " does not exist.");
        }
    }

    private void validatePositiveId(int id, String label) {
        if (id <= 0) {
            throw new IllegalArgumentException(label + " must be a positive number.");
        }
    }
}
