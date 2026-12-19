package com.hospital.service;

import com.hospital.dao.BillDAO;
import com.hospital.dao.PatientDAO;
import com.hospital.model.Bill;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class BillService {

    private static final BigDecimal MAX_AMOUNT = new BigDecimal("99999999.99");

    private final BillDAO billDAO;
    private final PatientDAO patientDAO;

    public BillService() {
        this.billDAO = new BillDAO();
        this.patientDAO = new PatientDAO();
    }

    public BillService(BillDAO billDAO, PatientDAO patientDAO) {
        this.billDAO = billDAO;
        this.patientDAO = patientDAO;
    }

    public int generateBill(Bill bill) throws SQLException {
        validateAndCalculateBill(bill);
        verifyPatientExists(bill.getPatientId());

        try {
            return billDAO.addBill(bill);
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalStateException(
                "Could not generate bill: referenced patient does not exist, or a database constraint failed.",
                e
            );
        }
    }

    public List<Bill> getAllBills() throws SQLException {
        return billDAO.getAllBills();
    }

    public Bill searchBillById(int billId) throws SQLException {
        validatePositiveId(billId, "Bill ID");
        return billDAO.getBillById(billId);
    }

    public List<Bill> getBillsByPatientId(int patientId) throws SQLException {
        validatePositiveId(patientId, "Patient ID");
        return billDAO.getBillsByPatientId(patientId);
    }

    public int getBillCount() throws SQLException {
        return billDAO.countBills();
    }

    public boolean updateBill(Bill bill) throws SQLException {
        if (bill == null) {
            throw new IllegalArgumentException("Bill details cannot be null.");
        }
        validatePositiveId(bill.getBillId(), "Bill ID");
        validateAndCalculateBill(bill);
        verifyPatientExists(bill.getPatientId());

        try {
            return billDAO.updateBill(bill);
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalStateException(
                "Could not update bill: referenced patient does not exist, or a database constraint failed.",
                e
            );
        }
    }

    public static LocalDate parseDate(String dateText) {
        if (dateText == null || dateText.trim().isEmpty()) {
            throw new IllegalArgumentException("Bill date is required (format: YYYY-MM-DD).");
        }
        try {
            return LocalDate.parse(dateText.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid bill date. Please use YYYY-MM-DD format.", e);
        }
    }

    private void validateAndCalculateBill(Bill bill) {
        if (bill == null) {
            throw new IllegalArgumentException("Bill details cannot be null.");
        }

        validatePositiveId(bill.getPatientId(), "Patient ID");

        BigDecimal consultationFee = validateAmount(bill.getConsultationFee(), "Consultation fee", true);
        BigDecimal additionalCharges = validateAmount(bill.getAdditionalCharges(), "Additional charges", false);

        if (bill.getBillDate() == null) {
            throw new IllegalArgumentException("Bill date is required.");
        }

        // Always compute total_amount from validated BigDecimal components
        BigDecimal totalAmount = consultationFee.add(additionalCharges).setScale(2, RoundingMode.UNNECESSARY);
        if (totalAmount.compareTo(MAX_AMOUNT) > 0) {
            throw new IllegalArgumentException("Total amount cannot exceed " + MAX_AMOUNT + ".");
        }

        bill.setConsultationFee(consultationFee);
        bill.setAdditionalCharges(additionalCharges);
        bill.setTotalAmount(totalAmount);
    }

    private BigDecimal validateAmount(BigDecimal amount, String label, boolean required) {
        if (amount == null) {
            if (required) {
                throw new IllegalArgumentException(label + " is required.");
            }
            return BigDecimal.ZERO.setScale(2, RoundingMode.UNNECESSARY);
        }
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(label + " cannot be negative.");
        }
        if (amount.compareTo(MAX_AMOUNT) > 0) {
            throw new IllegalArgumentException(label + " cannot exceed " + MAX_AMOUNT + ".");
        }
        if (amount.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException(label + " can have at most 2 decimal places.");
        }
        return amount.setScale(2, RoundingMode.UNNECESSARY);
    }

    private void verifyPatientExists(int patientId) throws SQLException {
        if (patientDAO.getPatientById(patientId) == null) {
            throw new IllegalArgumentException("Patient ID " + patientId + " does not exist.");
        }
    }

    private void validatePositiveId(int id, String label) {
        if (id <= 0) {
            throw new IllegalArgumentException(label + " must be a positive number.");
        }
    }
}
