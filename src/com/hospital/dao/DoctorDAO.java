package com.hospital.dao;

import com.hospital.db.DBConnection;
import com.hospital.model.Doctor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DoctorDAO {

    private static final String INSERT_SQL =
        "INSERT INTO doctors (full_name, specialization, phone, consultation_fee) VALUES (?, ?, ?, ?)";

    private static final String SELECT_ALL_SQL =
        "SELECT doctor_id, full_name, specialization, phone, consultation_fee FROM doctors ORDER BY doctor_id";

    private static final String SELECT_BY_ID_SQL =
        "SELECT doctor_id, full_name, specialization, phone, consultation_fee FROM doctors WHERE doctor_id = ?";

    private static final String UPDATE_SQL =
        "UPDATE doctors SET full_name = ?, specialization = ?, phone = ?, consultation_fee = ? WHERE doctor_id = ?";

    private static final String DELETE_SQL =
        "DELETE FROM doctors WHERE doctor_id = ?";

    private static final String COUNT_SQL =
        "SELECT COUNT(*) FROM doctors";

    public int addDoctor(Doctor doctor) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, doctor.getFullName());
            statement.setString(2, doctor.getSpecialization());
            statement.setString(3, doctor.getPhone());
            statement.setBigDecimal(4, doctor.getConsultationFee());

            int rowsAffected = statement.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Adding doctor failed, no rows inserted.");
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int generatedId = generatedKeys.getInt(1);
                    doctor.setDoctorId(generatedId);
                    return generatedId;
                } else {
                    throw new SQLException("Adding doctor failed, no generated ID returned.");
                }
            }
        }
    }

    public List<Doctor> getAllDoctors() throws SQLException {
        List<Doctor> doctors = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_ALL_SQL);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                doctors.add(mapRowToDoctor(resultSet));
            }
        }

        return doctors;
    }

    public Doctor getDoctorById(int doctorId) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_BY_ID_SQL)) {

            statement.setInt(1, doctorId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapRowToDoctor(resultSet);
                }
            }
        }

        return null;
    }

    public boolean updateDoctor(Doctor doctor) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_SQL)) {

            statement.setString(1, doctor.getFullName());
            statement.setString(2, doctor.getSpecialization());
            statement.setString(3, doctor.getPhone());
            statement.setBigDecimal(4, doctor.getConsultationFee());
            statement.setInt(5, doctor.getDoctorId());

            int rowsAffected = statement.executeUpdate();
            return rowsAffected > 0;
        }
    }

    public boolean deleteDoctor(int doctorId) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(DELETE_SQL)) {

            statement.setInt(1, doctorId);

            int rowsAffected = statement.executeUpdate();
            return rowsAffected > 0;
        }
    }

    public int countDoctors() throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(COUNT_SQL);
             ResultSet resultSet = statement.executeQuery()) {

            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
            return 0;
        }
    }

    private Doctor mapRowToDoctor(ResultSet resultSet) throws SQLException {
        return new Doctor(
            resultSet.getInt("doctor_id"),
            resultSet.getString("full_name"),
            resultSet.getString("specialization"),
            resultSet.getString("phone"),
            resultSet.getBigDecimal("consultation_fee")
        );
    }
}
