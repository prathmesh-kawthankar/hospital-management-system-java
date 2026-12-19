package com.hospital.dao;

import com.hospital.db.DBConnection;
import com.hospital.model.Bill;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class BillDAO {

    private static final String INSERT_SQL =
        "INSERT INTO bills (patient_id, consultation_fee, additional_charges, total_amount, bill_date) "
            + "VALUES (?, ?, ?, ?, ?)";

    private static final String SELECT_ALL_SQL =
        "SELECT bill_id, patient_id, consultation_fee, additional_charges, total_amount, bill_date "
            + "FROM bills ORDER BY bill_id";

    private static final String SELECT_BY_ID_SQL =
        "SELECT bill_id, patient_id, consultation_fee, additional_charges, total_amount, bill_date "
            + "FROM bills WHERE bill_id = ?";

    private static final String SELECT_BY_PATIENT_ID_SQL =
        "SELECT bill_id, patient_id, consultation_fee, additional_charges, total_amount, bill_date "
            + "FROM bills WHERE patient_id = ? ORDER BY bill_id";

    private static final String UPDATE_SQL =
        "UPDATE bills SET patient_id = ?, consultation_fee = ?, additional_charges = ?, total_amount = ?, bill_date = ? "
            + "WHERE bill_id = ?";

    private static final String COUNT_SQL =
        "SELECT COUNT(*) FROM bills";

    public int addBill(Bill bill) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            statement.setInt(1, bill.getPatientId());
            statement.setBigDecimal(2, bill.getConsultationFee());
            statement.setBigDecimal(3, bill.getAdditionalCharges());
            statement.setBigDecimal(4, bill.getTotalAmount());
            statement.setDate(5, Date.valueOf(bill.getBillDate()));

            int rowsAffected = statement.executeUpdate();
            if (rowsAffected == 0) {
                throw new SQLException("Creating bill failed, no rows inserted.");
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int generatedId = generatedKeys.getInt(1);
                    bill.setBillId(generatedId);
                    return generatedId;
                } else {
                    throw new SQLException("Creating bill failed, no generated ID returned.");
                }
            }
        }
    }

    public List<Bill> getAllBills() throws SQLException {
        List<Bill> bills = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_ALL_SQL);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                bills.add(mapRowToBill(resultSet));
            }
        }

        return bills;
    }

    public Bill getBillById(int billId) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_BY_ID_SQL)) {

            statement.setInt(1, billId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapRowToBill(resultSet);
                }
            }
        }

        return null;
    }

    public List<Bill> getBillsByPatientId(int patientId) throws SQLException {
        List<Bill> bills = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(SELECT_BY_PATIENT_ID_SQL)) {

            statement.setInt(1, patientId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    bills.add(mapRowToBill(resultSet));
                }
            }
        }

        return bills;
    }

    public boolean updateBill(Bill bill) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(UPDATE_SQL)) {

            statement.setInt(1, bill.getPatientId());
            statement.setBigDecimal(2, bill.getConsultationFee());
            statement.setBigDecimal(3, bill.getAdditionalCharges());
            statement.setBigDecimal(4, bill.getTotalAmount());
            statement.setDate(5, Date.valueOf(bill.getBillDate()));
            statement.setInt(6, bill.getBillId());

            int rowsAffected = statement.executeUpdate();
            return rowsAffected > 0;
        }
    }

    public int countBills() throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(COUNT_SQL);
             ResultSet resultSet = statement.executeQuery()) {

            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
            return 0;
        }
    }

    private Bill mapRowToBill(ResultSet resultSet) throws SQLException {
        return new Bill(
            resultSet.getInt("bill_id"),
            resultSet.getInt("patient_id"),
            resultSet.getBigDecimal("consultation_fee"),
            resultSet.getBigDecimal("additional_charges"),
            resultSet.getBigDecimal("total_amount"),
            resultSet.getDate("bill_date").toLocalDate()
        );
    }
}
