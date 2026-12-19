package com.hospital.dao;

import com.hospital.db.DBConnection;
import com.hospital.model.Appointment;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;

public class AppointmentDAO {

    private static final String INSERT_SQL =
        "INSERT INTO appointments (patient_id, doctor_id, appointment_date, appointment_time, status) VALUES (?, ?, ?, ?, ?)";

    private static final String SELECT_ALL_SQL =
        "SELECT appointment_id, patient_id, doctor_id, appointment_date, appointment_time, status "
            + "FROM appointments ORDER BY appointment_id";

    private static final String SELECT_BY_ID_SQL =
        "SELECT appointment_id, patient_id, doctor_id, appointment_date, appointment_time, status "
            + "FROM appointments WHERE appointment_id = ?";

    private static final String UPDATE_SQL =
        "UPDATE appointments SET patient_id = ?, doctor_id = ?, appointment_date = ?, appointment_time = ?, status = ? "
            + "WHERE appointment_id = ?";

    private static final String UPDATE_STATUS_SQL =
        "UPDATE appointments SET status = ? WHERE appointment_id = ?";

    private static final String COUNT_SQL =
        "SELECT COUNT(*) FROM appointments";

    public int addAppointment(Appointment appointment) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, appointment.getPatientId());
            statement.setInt(2, appointment.getDoctorId());
            statement.setDate(3, Date.valueOf(appointment.getAppointmentDate()));
            statement.setTime(4, Time.valueOf(appointment.getAppointmentTime()));
            statement.setString(5, appointment.getStatus());

            int rowsAffected = statement.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Booking appointment failed, no rows inserted.");
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int generatedId = generatedKeys.getInt(1);
                    appointment.setAppointmentId(generatedId);
                    return generatedId;
                } else {
                    throw new SQLException("Booking appointment failed, no generated ID returned.");
                }
            }
        }
    }

    public List<Appointment> getAllAppointments() throws SQLException {
        List<Appointment> appointments = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_ALL_SQL);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                appointments.add(mapRowToAppointment(resultSet));
            }
        }

        return appointments;
    }

    public Appointment getAppointmentById(int appointmentId) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_BY_ID_SQL)) {

            statement.setInt(1, appointmentId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapRowToAppointment(resultSet);
                }
            }
        }

        return null;
    }

    public boolean updateAppointment(Appointment appointment) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_SQL)) {

            statement.setInt(1, appointment.getPatientId());
            statement.setInt(2, appointment.getDoctorId());
            statement.setDate(3, Date.valueOf(appointment.getAppointmentDate()));
            statement.setTime(4, Time.valueOf(appointment.getAppointmentTime()));
            statement.setString(5, appointment.getStatus());
            statement.setInt(6, appointment.getAppointmentId());

            int rowsAffected = statement.executeUpdate();
            return rowsAffected > 0;
        }
    }

    public boolean updateAppointmentStatus(int appointmentId, String status) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_STATUS_SQL)) {

            statement.setString(1, status);
            statement.setInt(2, appointmentId);

            int rowsAffected = statement.executeUpdate();
            return rowsAffected > 0;
        }
    }

    public int countAppointments() throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(COUNT_SQL);
             ResultSet resultSet = statement.executeQuery()) {

            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
            return 0;
        }
    }

    private Appointment mapRowToAppointment(ResultSet resultSet) throws SQLException {
        return new Appointment(
            resultSet.getInt("appointment_id"),
            resultSet.getInt("patient_id"),
            resultSet.getInt("doctor_id"),
            resultSet.getDate("appointment_date").toLocalDate(),
            resultSet.getTime("appointment_time").toLocalTime(),
            resultSet.getString("status")
        );
    }
}
