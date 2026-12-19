package com.hospital.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Bill {

    private int billId;
    private int patientId;
    private BigDecimal consultationFee;
    private BigDecimal additionalCharges;
    private BigDecimal totalAmount;
    private LocalDate billDate;

    public Bill() {
    }

    // Constructor for creating a new bill before MySQL generates bill_id
    public Bill(int patientId, BigDecimal consultationFee, BigDecimal additionalCharges, LocalDate billDate) {
        this.patientId = patientId;
        this.consultationFee = consultationFee;
        this.additionalCharges = additionalCharges;
        this.billDate = billDate;
        if (consultationFee != null && additionalCharges != null) {
            this.totalAmount = consultationFee.add(additionalCharges);
        }
    }

    // Full constructor for bills loaded from or updated in MySQL
    public Bill(int billId, int patientId, BigDecimal consultationFee, BigDecimal additionalCharges,
                BigDecimal totalAmount, LocalDate billDate) {
        this.billId = billId;
        this.patientId = patientId;
        this.consultationFee = consultationFee;
        this.additionalCharges = additionalCharges;
        this.totalAmount = totalAmount;
        this.billDate = billDate;
    }

    public int getBillId() {
        return billId;
    }

    public void setBillId(int billId) {
        this.billId = billId;
    }

    public int getPatientId() {
        return patientId;
    }

    public void setPatientId(int patientId) {
        this.patientId = patientId;
    }

    public BigDecimal getConsultationFee() {
        return consultationFee;
    }

    public void setConsultationFee(BigDecimal consultationFee) {
        this.consultationFee = consultationFee;
    }

    public BigDecimal getAdditionalCharges() {
        return additionalCharges;
    }

    public void setAdditionalCharges(BigDecimal additionalCharges) {
        this.additionalCharges = additionalCharges;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public LocalDate getBillDate() {
        return billDate;
    }

    public void setBillDate(LocalDate billDate) {
        this.billDate = billDate;
    }

    @Override
    public String toString() {
        return String.format(
            "Bill [ID=%d, Patient ID=%d, Consultation Fee=%s, Additional Charges=%s, Total=%s, Date=%s]",
            billId,
            patientId,
            formatAmount(consultationFee),
            formatAmount(additionalCharges),
            formatAmount(totalAmount),
            billDate
        );
    }

    private String formatAmount(BigDecimal amount) {
        return (amount == null) ? "N/A" : String.format("%.2f", amount);
    }
}
