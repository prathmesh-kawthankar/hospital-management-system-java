package com.hospital.dao;

import com.hospital.db.DBConnection;
import com.hospital.model.Patient;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class PatientDAO {

    private static final String INSERT_SQL =
        "INSERT INTO patients (full_name, age, gender, phone, address, blood_group) VALUES (?, ?, ?, ?, ?, ?)";

    private static final String SELECT_ALL_SQL =
        "SELECT patient_id, full_name, age, gender, phone, address, blood_group FROM patients ORDER BY patient_id";

    private static final String SELECT_BY_ID_SQL =
        "SELECT patient_id, full_name, age, gender, phone, address, blood_group FROM patients WHERE patient_id = ?";

    private static final String UPDATE_SQL =
        "UPDATE patients SET full_name = ?, age = ?, gender = ?, phone = ?, address = ?, blood_group = ? WHERE patient_id = ?";

    private static final String DELETE_SQL =
        "DELETE FROM patients WHERE patient_id = ?";

    private static final String COUNT_SQL =
        "SELECT COUNT(*) FROM patients";

    public int addPatient(Patient patient) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, patient.getFullName());
            statement.setInt(2, patient.getAge());
            statement.setString(3, patient.getGender());
            statement.setString(4, patient.getPhone());
            setNullableString(statement, 5, patient.getAddress());
            setNullableString(statement, 6, patient.getBloodGroup());

            int rowsAffected = statement.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Adding patient failed, no rows inserted.");
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int generatedId = generatedKeys.getInt(1);
                    patient.setPatientId(generatedId);
                    return generatedId;
                } else {
                    throw new SQLException("Adding patient failed, no generated ID returned.");
                }
            }
        }
    }

    public List<Patient> getAllPatients() throws SQLException {
        List<Patient> patients = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_ALL_SQL);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                patients.add(mapRowToPatient(resultSet));
            }
        }

        return patients;
    }

    public Patient getPatientById(int patientId) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_BY_ID_SQL)) {

            statement.setInt(1, patientId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapRowToPatient(resultSet);
                }
            }
        }

        return null;
    }

    public boolean updatePatient(Patient patient) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_SQL)) {

            statement.setString(1, patient.getFullName());
            statement.setInt(2, patient.getAge());
            statement.setString(3, patient.getGender());
            statement.setString(4, patient.getPhone());
            setNullableString(statement, 5, patient.getAddress());
            setNullableString(statement, 6, patient.getBloodGroup());
            statement.setInt(7, patient.getPatientId());

            int rowsAffected = statement.executeUpdate();
            return rowsAffected > 0;
        }
    }

    public boolean deletePatient(int patientId) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(DELETE_SQL)) {

            statement.setInt(1, patientId);

            int rowsAffected = statement.executeUpdate();
            return rowsAffected > 0;
        }
    }

    public int countPatients() throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(COUNT_SQL);
             ResultSet resultSet = statement.executeQuery()) {

            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
            return 0;
        }
    }

    private Patient mapRowToPatient(ResultSet resultSet) throws SQLException {
        return new Patient(
            resultSet.getInt("patient_id"),
            resultSet.getString("full_name"),
            resultSet.getInt("age"),
            resultSet.getString("gender"),
            resultSet.getString("phone"),
            resultSet.getString("address"),
            resultSet.getString("blood_group")
        );
    }

    private void setNullableString(PreparedStatement statement, int index, String value) throws SQLException {
        if (value == null || value.isBlank()) {
            statement.setNull(index, Types.VARCHAR);
        } else {
            statement.setString(index, value);
        }
    }
}
