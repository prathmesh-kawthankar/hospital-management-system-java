package com.hospital.util;

import com.hospital.model.Appointment;
import com.hospital.model.Bill;
import com.hospital.model.Doctor;
import com.hospital.model.Patient;
import com.hospital.service.AppointmentService;
import com.hospital.service.BillService;
import com.hospital.service.DoctorService;
import com.hospital.service.PatientService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class ConsoleMenu {

    private final InputValidator input;
    private final PatientService patientService;
    private final DoctorService doctorService;
    private final AppointmentService appointmentService;
    private final BillService billService;

    public ConsoleMenu(Scanner scanner) {
        this.input = new InputValidator(scanner);
        this.patientService = new PatientService();
        this.doctorService = new DoctorService();
        this.appointmentService = new AppointmentService();
        this.billService = new BillService();
    }

    public void start() {
        try {
            boolean running = true;
            while (running) {
                printMainMenu();
                int choice = input.readInt("Enter your choice: ");

                switch (choice) {
                    case 1 -> patientMenu();
                    case 2 -> doctorMenu();
                    case 3 -> appointmentMenu();
                    case 4 -> billingMenu();
                    case 5 -> runAction(this::viewHospitalSummary);
                    case 0 -> {
                        running = false;
                        System.out.println("Thank you for using Hospital Management System. Goodbye!");
                    }
                    default -> System.out.println("Invalid choice. Please enter a number between 0 and 5.");
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println("\nInput closed. Exiting Hospital Management System.");
        }
    }

    private void printMainMenu() {
        System.out.println();
        System.out.println("========================================");
        System.out.println("       HOSPITAL MANAGEMENT SYSTEM");
        System.out.println("========================================");
        System.out.println("1. Patient Management");
        System.out.println("2. Doctor Management");
        System.out.println("3. Appointment Management");
        System.out.println("4. Billing Management");
        System.out.println("5. View Hospital Summary");
        System.out.println("0. Exit");
        System.out.println("========================================");
    }

    private void viewHospitalSummary() throws SQLException {
        System.out.println();
        System.out.println("========================================");
        System.out.println("           HOSPITAL SUMMARY");
        System.out.println("========================================");
        System.out.println("Total Patients     : " + patientService.getPatientCount());
        System.out.println("Total Doctors      : " + doctorService.getDoctorCount());
        System.out.println("Total Appointments : " + appointmentService.getAppointmentCount());
        System.out.println("Total Bills        : " + billService.getBillCount());
        System.out.println("========================================");
    }

    // ==================== PATIENT SUBMENU ====================

    private void patientMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--- Patient Management ---");
            System.out.println("1. Add Patient");
            System.out.println("2. View All Patients");
            System.out.println("3. Search Patient by ID");
            System.out.println("4. Update Patient");
            System.out.println("5. Delete Patient");
            System.out.println("0. Back to Main Menu");

            int choice = input.readInt("Enter your choice: ");
            switch (choice) {
                case 1 -> runAction(this::addPatient);
                case 2 -> runAction(this::viewAllPatients);
                case 3 -> runAction(this::searchPatientById);
                case 4 -> runAction(this::updatePatient);
                case 5 -> runAction(this::deletePatient);
                case 0 -> back = true;
                default -> System.out.println("Invalid choice. Please enter a number between 0 and 5.");
            }
        }
    }

    private void addPatient() throws SQLException {
        System.out.println("\n[Add Patient]");
        String fullName = input.readRequiredString("Full Name: ");
        int age = input.readInt("Age: ");
        String gender = input.readRequiredString("Gender: ");
        String phone = input.readRequiredString("Phone: ");
        String address = input.readOptionalString("Address (optional, press Enter to skip): ");
        String bloodGroup = input.readOptionalString("Blood Group (optional, e.g., O+, press Enter to skip): ");

        Patient patient = new Patient(fullName, age, gender, phone, address, bloodGroup);
        int id = patientService.addPatient(patient);
        System.out.println("Success: Patient added with ID " + id + ".");
    }

    private void viewAllPatients() throws SQLException {
        System.out.println("\n[All Patients]");
        List<Patient> patients = patientService.getAllPatients();
        if (patients.isEmpty()) {
            System.out.println("No patients found.");
            return;
        }
        for (Patient patient : patients) {
            System.out.println(patient);
        }
        System.out.println("Total patients: " + patients.size());
    }

    private void searchPatientById() throws SQLException {
        System.out.println("\n[Search Patient]");
        int patientId = input.readPositiveInt("Enter Patient ID: ");
        Patient patient = patientService.searchPatientById(patientId);
        if (patient == null) {
            System.out.println("Patient with ID " + patientId + " was not found.");
        } else {
            System.out.println(patient);
        }
    }

    private void updatePatient() throws SQLException {
        System.out.println("\n[Update Patient]");
        int patientId = input.readPositiveInt("Enter Patient ID to update: ");
        Patient existing = patientService.searchPatientById(patientId);
        if (existing == null) {
            System.out.println("Patient with ID " + patientId + " was not found.");
            return;
        }

        System.out.println("Current: " + existing);
        System.out.println("Press Enter to keep the existing value.");

        existing.setFullName(input.readStringKeepCurrent("Full Name [" + existing.getFullName() + "]: ", existing.getFullName()));
        existing.setAge(input.readOptionalInt("Age [" + existing.getAge() + "]: ", existing.getAge()));
        existing.setGender(input.readStringKeepCurrent("Gender [" + existing.getGender() + "]: ", existing.getGender()));
        existing.setPhone(input.readStringKeepCurrent("Phone [" + existing.getPhone() + "]: ", existing.getPhone()));
        existing.setAddress(input.readStringKeepCurrent("Address [" + displayOptional(existing.getAddress()) + "]: ", existing.getAddress()));
        existing.setBloodGroup(input.readStringKeepCurrent("Blood Group [" + displayOptional(existing.getBloodGroup()) + "]: ", existing.getBloodGroup()));

        if (patientService.updatePatient(existing)) {
            System.out.println("Success: Patient ID " + patientId + " updated.");
        } else {
            System.out.println("Patient with ID " + patientId + " was not found.");
        }
    }

    private void deletePatient() throws SQLException {
        System.out.println("\n[Delete Patient]");
        int patientId = input.readPositiveInt("Enter Patient ID to delete: ");
        Patient existing = patientService.searchPatientById(patientId);
        if (existing == null) {
            System.out.println("Patient with ID " + patientId + " was not found.");
            return;
        }

        System.out.println("Selected: " + existing);
        if (!input.readConfirm("Are you sure you want to delete this patient?")) {
            System.out.println("Delete cancelled.");
            return;
        }

        if (patientService.deletePatient(patientId)) {
            System.out.println("Success: Patient ID " + patientId + " deleted.");
        } else {
            System.out.println("Patient with ID " + patientId + " was not found.");
        }
    }

    // ==================== DOCTOR SUBMENU ====================

    private void doctorMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--- Doctor Management ---");
            System.out.println("1. Add Doctor");
            System.out.println("2. View All Doctors");
            System.out.println("3. Search Doctor by ID");
            System.out.println("4. Update Doctor");
            System.out.println("5. Delete Doctor");
            System.out.println("0. Back to Main Menu");

            int choice = input.readInt("Enter your choice: ");
            switch (choice) {
                case 1 -> runAction(this::addDoctor);
                case 2 -> runAction(this::viewAllDoctors);
                case 3 -> runAction(this::searchDoctorById);
                case 4 -> runAction(this::updateDoctor);
                case 5 -> runAction(this::deleteDoctor);
                case 0 -> back = true;
                default -> System.out.println("Invalid choice. Please enter a number between 0 and 5.");
            }
        }
    }

    private void addDoctor() throws SQLException {
        System.out.println("\n[Add Doctor]");
        String fullName = input.readRequiredString("Full Name: ");
        String specialization = input.readRequiredString("Specialization: ");
        String phone = input.readRequiredString("Phone: ");
        BigDecimal fee = input.readBigDecimal("Consultation Fee: ");

        Doctor doctor = new Doctor(fullName, specialization, phone, fee);
        int id = doctorService.addDoctor(doctor);
        System.out.println("Success: Doctor added with ID " + id + ".");
    }

    private void viewAllDoctors() throws SQLException {
        System.out.println("\n[All Doctors]");
        List<Doctor> doctors = doctorService.getAllDoctors();
        if (doctors.isEmpty()) {
            System.out.println("No doctors found.");
            return;
        }
        for (Doctor doctor : doctors) {
            System.out.println(doctor);
        }
        System.out.println("Total doctors: " + doctors.size());
    }

    private void searchDoctorById() throws SQLException {
        System.out.println("\n[Search Doctor]");
        int doctorId = input.readPositiveInt("Enter Doctor ID: ");
        Doctor doctor = doctorService.searchDoctorById(doctorId);
        if (doctor == null) {
            System.out.println("Doctor with ID " + doctorId + " was not found.");
        } else {
            System.out.println(doctor);
        }
    }

    private void updateDoctor() throws SQLException {
        System.out.println("\n[Update Doctor]");
        int doctorId = input.readPositiveInt("Enter Doctor ID to update: ");
        Doctor existing = doctorService.searchDoctorById(doctorId);
        if (existing == null) {
            System.out.println("Doctor with ID " + doctorId + " was not found.");
            return;
        }

        System.out.println("Current: " + existing);
        System.out.println("Press Enter to keep the existing value.");

        existing.setFullName(input.readStringKeepCurrent("Full Name [" + existing.getFullName() + "]: ", existing.getFullName()));
        existing.setSpecialization(input.readStringKeepCurrent("Specialization [" + existing.getSpecialization() + "]: ", existing.getSpecialization()));
        existing.setPhone(input.readStringKeepCurrent("Phone [" + existing.getPhone() + "]: ", existing.getPhone()));
        existing.setConsultationFee(input.readOptionalBigDecimal("Consultation Fee [" + existing.getConsultationFee() + "]: ", existing.getConsultationFee()));

        if (doctorService.updateDoctor(existing)) {
            System.out.println("Success: Doctor ID " + doctorId + " updated.");
        } else {
            System.out.println("Doctor with ID " + doctorId + " was not found.");
        }
    }

    private void deleteDoctor() throws SQLException {
        System.out.println("\n[Delete Doctor]");
        int doctorId = input.readPositiveInt("Enter Doctor ID to delete: ");
        Doctor existing = doctorService.searchDoctorById(doctorId);
        if (existing == null) {
            System.out.println("Doctor with ID " + doctorId + " was not found.");
            return;
        }

        System.out.println("Selected: " + existing);
        if (!input.readConfirm("Are you sure you want to delete this doctor?")) {
            System.out.println("Delete cancelled.");
            return;
        }

        if (doctorService.deleteDoctor(doctorId)) {
            System.out.println("Success: Doctor ID " + doctorId + " deleted.");
        } else {
            System.out.println("Doctor with ID " + doctorId + " was not found.");
        }
    }

    // ==================== APPOINTMENT SUBMENU ====================

    private void appointmentMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--- Appointment Management ---");
            System.out.println("1. Book Appointment");
            System.out.println("2. View All Appointments");
            System.out.println("3. Search Appointment by ID");
            System.out.println("4. Update Appointment Details");
            System.out.println("5. Update Appointment Status");
            System.out.println("6. Cancel Appointment");
            System.out.println("0. Back to Main Menu");

            int choice = input.readInt("Enter your choice: ");
            switch (choice) {
                case 1 -> runAction(this::bookAppointment);
                case 2 -> runAction(this::viewAllAppointments);
                case 3 -> runAction(this::searchAppointmentById);
                case 4 -> runAction(this::updateAppointment);
                case 5 -> runAction(this::updateAppointmentStatus);
                case 6 -> runAction(this::cancelAppointment);
                case 0 -> back = true;
                default -> System.out.println("Invalid choice. Please enter a number between 0 and 6.");
            }
        }
    }

    private void bookAppointment() throws SQLException {
        System.out.println("\n[Book Appointment]");
        int patientId = input.readPositiveInt("Patient ID: ");
        int doctorId = input.readPositiveInt("Doctor ID: ");
        LocalDate date = input.readDate("Appointment Date (YYYY-MM-DD): ");
        LocalTime time = input.readTime("Appointment Time (HH:MM or HH:MM:SS): ");
        String status = input.readOptionalString("Status (BOOKED/COMPLETED/CANCELLED, Enter for BOOKED): ");

        Appointment appointment = new Appointment(patientId, doctorId, date, time, status);
        int id = appointmentService.bookAppointment(appointment);
        System.out.println("Success: Appointment booked with ID " + id + " (Status: " + appointment.getStatus() + ").");
    }

    private void viewAllAppointments() throws SQLException {
        System.out.println("\n[All Appointments]");
        List<Appointment> appointments = appointmentService.getAllAppointments();
        if (appointments.isEmpty()) {
            System.out.println("No appointments found.");
            return;
        }
        for (Appointment appointment : appointments) {
            System.out.println(appointment);
        }
        System.out.println("Total appointments: " + appointments.size());
    }

    private void searchAppointmentById() throws SQLException {
        System.out.println("\n[Search Appointment]");
        int appointmentId = input.readPositiveInt("Enter Appointment ID: ");
        Appointment appointment = appointmentService.searchAppointmentById(appointmentId);
        if (appointment == null) {
            System.out.println("Appointment with ID " + appointmentId + " was not found.");
        } else {
            System.out.println(appointment);
        }
    }

    private void updateAppointment() throws SQLException {
        System.out.println("\n[Update Appointment]");
        int appointmentId = input.readPositiveInt("Enter Appointment ID to update: ");
        Appointment existing = appointmentService.searchAppointmentById(appointmentId);
        if (existing == null) {
            System.out.println("Appointment with ID " + appointmentId + " was not found.");
            return;
        }

        System.out.println("Current: " + existing);
        System.out.println("Press Enter to keep the existing value.");

        existing.setPatientId(input.readOptionalInt("Patient ID [" + existing.getPatientId() + "]: ", existing.getPatientId()));
        existing.setDoctorId(input.readOptionalInt("Doctor ID [" + existing.getDoctorId() + "]: ", existing.getDoctorId()));
        existing.setAppointmentDate(input.readOptionalDate("Date [" + existing.getAppointmentDate() + "]: ", existing.getAppointmentDate()));
        existing.setAppointmentTime(input.readOptionalTime("Time [" + existing.getAppointmentTime() + "]: ", existing.getAppointmentTime()));
        existing.setStatus(input.readStringKeepCurrent("Status [" + existing.getStatus() + "]: ", existing.getStatus()));

        if (appointmentService.updateAppointment(existing)) {
            System.out.println("Success: Appointment ID " + appointmentId + " updated.");
        } else {
            System.out.println("Appointment with ID " + appointmentId + " was not found.");
        }
    }

    private void updateAppointmentStatus() throws SQLException {
        System.out.println("\n[Update Appointment Status]");
        int appointmentId = input.readPositiveInt("Enter Appointment ID: ");
        String status = input.readRequiredString("New Status (BOOKED/COMPLETED/CANCELLED): ");

        if (appointmentService.updateAppointmentStatus(appointmentId, status)) {
            System.out.println("Success: Appointment ID " + appointmentId + " status updated to " + status.toUpperCase() + ".");
        } else {
            System.out.println("Appointment with ID " + appointmentId + " was not found.");
        }
    }

    private void cancelAppointment() throws SQLException {
        System.out.println("\n[Cancel Appointment]");
        int appointmentId = input.readPositiveInt("Enter Appointment ID to cancel: ");
        Appointment existing = appointmentService.searchAppointmentById(appointmentId);
        if (existing == null) {
            System.out.println("Appointment with ID " + appointmentId + " was not found.");
            return;
        }

        System.out.println("Selected: " + existing);
        if (!input.readConfirm("Are you sure you want to cancel this appointment?")) {
            System.out.println("Cancellation aborted.");
            return;
        }

        if (appointmentService.cancelAppointment(appointmentId)) {
            System.out.println("Success: Appointment ID " + appointmentId + " cancelled.");
        } else {
            System.out.println("Appointment with ID " + appointmentId + " was not found.");
        }
    }

    // ==================== BILLING SUBMENU ====================

    private void billingMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("--- Billing Management ---");
            System.out.println("1. Generate Bill");
            System.out.println("2. View All Bills");
            System.out.println("3. Search Bill by ID");
            System.out.println("4. View Bills by Patient ID");
            System.out.println("5. Update Bill");
            System.out.println("0. Back to Main Menu");

            int choice = input.readInt("Enter your choice: ");
            switch (choice) {
                case 1 -> runAction(this::generateBill);
                case 2 -> runAction(this::viewAllBills);
                case 3 -> runAction(this::searchBillById);
                case 4 -> runAction(this::viewBillsByPatientId);
                case 5 -> runAction(this::updateBill);
                case 0 -> back = true;
                default -> System.out.println("Invalid choice. Please enter a number between 0 and 5.");
            }
        }
    }

    private void generateBill() throws SQLException {
        System.out.println("\n[Generate Bill]");
        int patientId = input.readPositiveInt("Patient ID: ");
        BigDecimal consultationFee = input.readBigDecimal("Consultation Fee: ");
        BigDecimal additionalCharges = input.readOptionalBigDecimal(
            "Additional Charges (optional, press Enter for 0.00): ",
            BigDecimal.ZERO
        );
        LocalDate billDate = input.readDate("Bill Date (YYYY-MM-DD): ");

        Bill bill = new Bill(patientId, consultationFee, additionalCharges, billDate);
        int id = billService.generateBill(bill);
        System.out.println("Success: Bill generated with ID " + id + " (Total Amount: " + bill.getTotalAmount() + ").");
    }

    private void viewAllBills() throws SQLException {
        System.out.println("\n[All Bills]");
        List<Bill> bills = billService.getAllBills();
        if (bills.isEmpty()) {
            System.out.println("No bills found.");
            return;
        }
        for (Bill bill : bills) {
            System.out.println(bill);
        }
        System.out.println("Total bills: " + bills.size());
    }

    private void searchBillById() throws SQLException {
        System.out.println("\n[Search Bill]");
        int billId = input.readPositiveInt("Enter Bill ID: ");
        Bill bill = billService.searchBillById(billId);
        if (bill == null) {
            System.out.println("Bill with ID " + billId + " was not found.");
        } else {
            System.out.println(bill);
        }
    }

    private void viewBillsByPatientId() throws SQLException {
        System.out.println("\n[Bills by Patient]");
        int patientId = input.readPositiveInt("Enter Patient ID: ");
        List<Bill> bills = billService.getBillsByPatientId(patientId);
        if (bills.isEmpty()) {
            System.out.println("No bills found for Patient ID " + patientId + ".");
            return;
        }
        for (Bill bill : bills) {
            System.out.println(bill);
        }
        System.out.println("Total bills for Patient ID " + patientId + ": " + bills.size());
    }

    private void updateBill() throws SQLException {
        System.out.println("\n[Update Bill]");
        int billId = input.readPositiveInt("Enter Bill ID to update: ");
        Bill existing = billService.searchBillById(billId);
        if (existing == null) {
            System.out.println("Bill with ID " + billId + " was not found.");
            return;
        }

        System.out.println("Current: " + existing);
        System.out.println("Press Enter to keep the existing value.");

        existing.setPatientId(input.readOptionalInt("Patient ID [" + existing.getPatientId() + "]: ", existing.getPatientId()));
        existing.setConsultationFee(input.readOptionalBigDecimal(
            "Consultation Fee [" + existing.getConsultationFee() + "]: ",
            existing.getConsultationFee()
        ));
        existing.setAdditionalCharges(input.readOptionalBigDecimal(
            "Additional Charges [" + existing.getAdditionalCharges() + "]: ",
            existing.getAdditionalCharges()
        ));
        existing.setBillDate(input.readOptionalDate("Bill Date [" + existing.getBillDate() + "]: ", existing.getBillDate()));

        if (billService.updateBill(existing)) {
            System.out.println("Success: Bill ID " + billId + " updated (New Total: " + existing.getTotalAmount() + ").");
        } else {
            System.out.println("Bill with ID " + billId + " was not found.");
        }
    }

    // ==================== HELPERS ====================

    @FunctionalInterface
    private interface MenuAction {
        void execute() throws SQLException;
    }

    private void runAction(MenuAction action) {
        try {
            action.execute();
        } catch (IllegalArgumentException e) {
            System.out.println("Validation Error: " + e.getMessage());
        } catch (IllegalStateException e) {
            System.out.println("Operation Blocked: " + e.getMessage());
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }

    private String displayOptional(String value) {
        return (value == null || value.isBlank()) ? "N/A" : value;
    }
}
