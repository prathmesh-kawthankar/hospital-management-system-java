package com.hospital.model;

public class Patient {

    private int patientId;
    private String fullName;
    private int age;
    private String gender;
    private String phone;
    private String address;
    private String bloodGroup;

    public Patient() {
    }

    // Constructor for creating a new patient before MySQL generates patient_id
    public Patient(String fullName, int age, String gender, String phone, String address, String bloodGroup) {
        this.fullName = fullName;
        this.age = age;
        this.gender = gender;
        this.phone = phone;
        this.address = address;
        this.bloodGroup = bloodGroup;
    }

    // Full constructor for patients loaded from or updated in MySQL
    public Patient(int patientId, String fullName, int age, String gender, String phone, String address, String bloodGroup) {
        this.patientId = patientId;
        this.fullName = fullName;
        this.age = age;
        this.gender = gender;
        this.phone = phone;
        this.address = address;
        this.bloodGroup = bloodGroup;
    }

    public int getPatientId() {
        return patientId;
    }

    public void setPatientId(int patientId) {
        this.patientId = patientId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(String bloodGroup) {
        this.bloodGroup = bloodGroup;
    }

    @Override
    public String toString() {
        String displayAddress = (address == null || address.isBlank()) ? "N/A" : address;
        String displayBloodGroup = (bloodGroup == null || bloodGroup.isBlank()) ? "N/A" : bloodGroup;

        return String.format(
            "Patient [ID=%d, Name=%s, Age=%d, Gender=%s, Phone=%s, Address=%s, Blood Group=%s]",
            patientId, fullName, age, gender, phone, displayAddress, displayBloodGroup
        );
    }
}
