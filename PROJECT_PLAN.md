# Hospital Management System â€” Project Plan

## 1. Project Overview

**Project title:** Hospital Management System  
**Project type:** Java console-based application  
**Project owner:** `<YOUR_NAME>`  
**Purpose:** College-level Java mini project demonstrating Core Java, Object-Oriented Programming (OOP), JDBC, and MySQL.

This is a menu-driven application that runs in the terminal/console. It is **not** a website, web application, or Java Swing desktop GUI.

The system helps a small hospital maintain basic information about patients, doctors, appointments, and bills.

## 2. Development Environment

Use the following confirmed development environment:

| Tool | Version / Details |
|---|---|
| Operating system | Windows 11 |
| IDE | Visual Studio Code (VS Code) |
| Java | JDK 25 |
| Database | MySQL 8.x |
| Database connectivity | JDBC |
| Terminal | VS Code integrated PowerShell |
| Version control | Git and GitHub |

Use the MySQL Connector/J JDBC driver compatible with the installed MySQL setup. Do not commit database passwords or other secrets to GitHub.

### 2.1 VS Code Setup and Recommended Extension

1. Open the project folder in **Visual Studio Code** (`File > Open Folder...`).
2. Open the Extensions view (`Ctrl+Shift+X`).
3. Install **Extension Pack for Java** by Microsoft (extension ID: `vscjava.vscode-java-pack`).
   - This pack includes Language Support for Java (by Red Hat), Debugger for Java, Test Runner for Java, Maven/Gradle support, and Project Manager for Java.
   - No web, Spring, or GUI extensions are needed for this project.
4. Set **PowerShell** as the default terminal profile in VS Code:
   - Press `Ctrl+Shift+P`, run **`Terminal: Select Default Profile`**, and select **PowerShell**.
   - Open the integrated PowerShell terminal with `` Ctrl+` `` or **`Terminal > New Terminal`**.

### 2.2 JDK 25 Configuration in VS Code

1. Verify JDK 25 in VS Code's integrated PowerShell terminal:

   ```powershell
   java -version
   javac -version
   where.exe java
   where.exe javac
   ```

   Both `java` and `javac` should report JDK 25. If they are not found, set `JAVA_HOME` to your actual JDK 25 installation folder and add `%JAVA_HOME%\bin` to your Windows User `PATH` (verify the path first; do not guess it).

2. Point VS Code to JDK 25:
   - Press `Ctrl+Shift+P` and run **`Java: Configure Java Runtime`**.
   - Under **Java Tooling Runtime** and **Project JDKs**, verify that **JavaSE-25** is detected and selected.

3. Configure workspace settings in `.vscode/settings.json` (replace `<PATH_TO_JDK_25>` with your verified JDK 25 folder path, using escaped backslashes `\\` or forward slashes `/`):

   ```json
   {
     "java.configuration.runtimes": [
       {
         "name": "JavaSE-25",
         "path": "<PATH_TO_JDK_25>",
         "default": true
       }
     ],
     "java.project.sourcePaths": ["src"],
     "java.project.outputPath": "bin",
     "java.project.referencedLibraries": [
       "lib/**/*.jar"
     ],
     "terminal.integrated.defaultProfile.windows": "PowerShell"
   }
   ```

   This lets VS Code compile the project using `src/`, output `.class` files to `bin/`, and automatically recognize `lib/mysql-connector-j.jar` without requiring Maven or Gradle.

   > **Note:** After changing JDK settings, if VS Code still shows an old runtime, press `Ctrl+Shift+P` and run **`Java: Clean Java Language Server Workspace`**, then reload VS Code.

### 2.3 Running and Debugging Java Programs in VS Code

Because this is an interactive console application using `Scanner`, always run and debug it in **VS Code's integrated PowerShell terminal** (not the Debug Console, which does not accept standard input easily).

#### Running with VS Code UI
- Open `src/com/hospital/Main.java`.
- Click the **`Run`** CodeLens link directly above `public static void main(String[] args)`, or press **`Ctrl+F5`** (`Run > Run Without Debugging`).
- Enter menu choices and input directly in the integrated PowerShell terminal.

#### Running manually in VS Code's integrated PowerShell terminal
On Windows, use `;` (semicolon) as the classpath separator.

```powershell
# Compile all Java files into bin/
javac -d bin -cp "lib/mysql-connector-j.jar" (Get-ChildItem -Recurse -Filter *.java -Path src | ForEach-Object { $_.FullName })

# Run the application
java -cp "bin;lib/mysql-connector-j.jar" com.hospital.Main
```

*(For quick testing of a single file with no external library, such as `Main.java` during M1:)*

```powershell
javac -d bin src/com/hospital/Main.java
java -cp bin com.hospital.Main
```

#### Debugging in VS Code
1. Click in the gutter to the left of a line number (or press **`F9`**) to set a breakpoint.
2. Open `src/com/hospital/Main.java` and click the **`Debug`** CodeLens link above `main`, or press **`F5`** (`Run > Start Debugging`).
3. Create `.vscode/launch.json` via **`Run and Debug` > `create a launch.json file`** so debugging always attaches to the integrated PowerShell terminal:

   ```json
   {
     "version": "0.2.0",
     "configurations": [
       {
         "type": "java",
         "name": "Run Hospital Management System",
         "request": "launch",
         "mainClass": "com.hospital.Main",
         "console": "integratedTerminal"
       }
     ]
   }
   ```

4. Use standard debug controls when paused at a breakpoint:
   - **`F5`** â€” Continue
   - **`F10`** â€” Step Over
   - **`F11`** â€” Step Into
   - **`Shift+F11`** â€” Step Out
   - **`Shift+F5`** â€” Stop
   - Inspect live values in the **Variables**, **Watch**, and **Call Stack** panels.

## 3. Technology Stack

- **Core Java:** application logic and console interaction
- **OOP:** classes, objects, encapsulation, inheritance, and polymorphism where appropriate
- **Collections:** `ArrayList` for handling records in application memory where useful
- **JDBC:** communication between Java and MySQL
- **MySQL:** persistent storage for hospital records
- **Scanner:** reading menu choices and user input
- **Exception handling:** handling invalid input and database errors

Do not add Spring Boot, JSP, Servlets, HTML, CSS, JavaScript, or a web server. The required application is console-based.

## 4. Main Objectives

1. Provide a simple text-based menu for hospital staff.
2. Register and manage patient records.
3. Maintain doctor information.
4. Book and manage appointments.
5. Generate and view basic patient bills.
6. Store records in MySQL so they remain available after the program closes.
7. Keep the code modular, readable, and suitable for a Java beginner to explain during a college viva.

## 5. Functional Requirements

### 5.1 Main Menu

Display a menu similar to:

```text
========================================
       HOSPITAL MANAGEMENT SYSTEM
========================================
1. Patient Management
2. Doctor Management
3. Appointment Management
4. Billing Management
5. View Hospital Summary
0. Exit
========================================
Enter your choice:
```

The menu should continue until the user chooses Exit.

### 5.2 Patient Management

- Add a patient.
- View all patients.
- Search for a patient by patient ID.
- Update patient details.
- Delete a patient record.
- Validate required fields before saving.

Suggested patient fields:

- Patient ID (generated by the system)
- Full name
- Age
- Gender
- Phone number
- Address
- Blood group

### 5.3 Doctor Management

- Add a doctor.
- View all doctors.
- Search for a doctor by doctor ID.
- Update doctor details.
- Delete a doctor record.

Suggested doctor fields:

- Doctor ID (generated by the system)
- Full name
- Specialization
- Phone number
- Consultation fee

### 5.4 Appointment Management

- Book an appointment for an existing patient with an existing doctor.
- View all appointments.
- Search for an appointment by appointment ID.
- Update appointment date/time or status.
- Cancel an appointment.

Suggested appointment fields:

- Appointment ID (generated by the system)
- Patient ID
- Doctor ID
- Appointment date
- Appointment time
- Status (BOOKED, COMPLETED, or CANCELLED)

Validate that the referenced patient and doctor exist before booking.

### 5.5 Billing Management

- Create a bill for a patient.
- Store consultation fee and any additional charges.
- Calculate the total amount.
- View bills and search by bill ID or patient ID.

Keep billing calculations simple and clearly explainable. This is an academic demonstration, not a real hospital payment system.

### 5.6 Hospital Summary

Show basic counts, such as:

- Total patients
- Total doctors
- Total appointments
- Total bills

Use database queries for these totals.

## 6. Database Requirements

Create a MySQL database named:

```sql
CREATE DATABASE hospital_management_system;
```

Suggested tables:

### `patients`

| Column | Suggested type | Notes |
|---|---|---|
| patient_id | INT | Primary key, auto-increment |
| full_name | VARCHAR(100) | Required |
| age | INT | Required |
| gender | VARCHAR(20) | Required |
| phone | VARCHAR(20) | Required |
| address | VARCHAR(255) | Optional |
| blood_group | VARCHAR(5) | Optional |

### `doctors`

| Column | Suggested type | Notes |
|---|---|---|
| doctor_id | INT | Primary key, auto-increment |
| full_name | VARCHAR(100) | Required |
| specialization | VARCHAR(100) | Required |
| phone | VARCHAR(20) | Required |
| consultation_fee | DECIMAL(10,2) | Required |

### `appointments`

| Column | Suggested type | Notes |
|---|---|---|
| appointment_id | INT | Primary key, auto-increment |
| patient_id | INT | Foreign key to patients |
| doctor_id | INT | Foreign key to doctors |
| appointment_date | DATE | Required |
| appointment_time | TIME | Required |
| status | VARCHAR(20) | Required |

### `bills`

| Column | Suggested type | Notes |
|---|---|---|
| bill_id | INT | Primary key, auto-increment |
| patient_id | INT | Foreign key to patients |
| consultation_fee | DECIMAL(10,2) | Required |
| additional_charges | DECIMAL(10,2) | Default 0 |
| total_amount | DECIMAL(10,2) | Required |
| bill_date | DATE | Required |

Use primary keys, foreign keys, appropriate `NOT NULL` constraints, and prepared statements. Keep the SQL creation script in the project so the database can be recreated.

## 7. Suggested Project Structure

```text
HospitalManagementSystem/
|
|-- .gitignore
|-- README.md
|-- PROJECT_PLAN.md
|-- .vscode/
|   |-- settings.json
|   `-- launch.json
|-- database/
|   |-- schema.sql
|   `-- sample_data.sql
|
|-- lib/
|   `-- mysql-connector-j.jar
|
|-- bin/                      (compiled .class files, ignored by Git)
|
`-- src/
    `-- com/
        `-- hospital/
            |-- Main.java
            |-- db/
            |   `-- DBConnection.java
            |-- model/
            |   |-- Patient.java
            |   |-- Doctor.java
            |   |-- Appointment.java
            |   `-- Bill.java
            |-- dao/
            |   |-- PatientDAO.java
            |   |-- DoctorDAO.java
            |   |-- AppointmentDAO.java
            |   `-- BillDAO.java
            |-- service/
            |   |-- PatientService.java
            |   |-- DoctorService.java
            |   |-- AppointmentService.java
            |   `-- BillService.java
            `-- util/
                |-- InputValidator.java
                `-- ConsoleMenu.java
```

Keep the structure straightforward. Do not create unnecessary classes or layers just to make the project look bigger.

## 8. Application Flow

```text
Main Menu
   |
   +--> Patient Management --> PatientService --> PatientDAO --+
   |                                                           |
   +--> Doctor Management ----> DoctorService --> DoctorDAO ---+
   |                                                           |
   +--> Appointment Management -> AppointmentService -> DAO ---+--> JDBC --> MySQL
   |                                                           |
   +--> Billing Management ---> BillService -----> BillDAO ----+
```

- **Model:** represents data, such as Patient and Doctor.
- **DAO:** contains SQL operations for create, read, update, and delete.
- **Service:** performs validations and application rules.
- **Main / Menu:** displays options and accepts console input.
- **DBConnection:** creates the JDBC database connection.

## 9. Implementation Milestones

Complete the project in small, testable stages.

- [x] **M1 â€” Project setup:** create folders/packages, configure VS Code with Extension Pack for Java and JDK 25, and confirm a minimal Java program compiles and runs in VS Code's integrated PowerShell terminal.
- [x] **M2 â€” Database setup:** create the database and tables using `schema.sql`.
- [x] **M3 â€” JDBC connection:** configure and test `DBConnection.java`.
- [x] **M4 â€” Patient module:** implement and test patient CRUD.
- [x] **M5 â€” Doctor module:** implement and test doctor CRUD.
- [x] **M6 â€” Appointment module:** implement booking, viewing, updating, and cancellation.
- [x] **M7 â€” Billing module:** implement bill creation and total calculation.
- [x] **M8 â€” Main menu:** connect all modules and Hospital Summary (`5. View Hospital Summary`, `0. Exit`) to the console menu.
- [x] **M9 â€” Validation and testing:** test invalid input, missing IDs, and database errors.
- [x] **M10 â€” Documentation:** finish README, screenshots, sample output, and viva notes.

Do not start the next milestone until the current one compiles and its basic tests pass.

## 10. Coding Rules

1. Use beginner-friendly Java; avoid unnecessarily advanced frameworks or patterns.
2. Use clear class, method, and variable names.
3. Keep fields private and expose appropriate constructors/getters/setters.
4. Use `PreparedStatement` for all SQL statements that include user input.
5. Close JDBC resources using try-with-resources.
6. Do not concatenate user input into SQL queries.
7. Validate input and handle invalid menu choices without crashing.
8. Do not silently ignore exceptions; show a helpful message and log useful debugging details where appropriate.
9. Do not store real patient or sensitive medical information. Use fictional sample records only.
10. Keep database credentials outside source control (for example, in a local configuration file excluded by `.gitignore`).
11. Do not claim a feature is complete until it has been run and tested.
12. Keep the application console-based throughout the project.

## 11. Testing Checklist

- [x] Application starts and displays the main menu.
- [x] Exit option closes the application cleanly.
- [x] Patient can be added, viewed, searched, updated, and deleted.
- [x] Doctor can be added, viewed, searched, updated, and deleted.
- [x] Appointment cannot be booked for a non-existent patient or doctor.
- [x] Appointment can be viewed, updated, and cancelled.
- [x] Bill total is calculated correctly.
- [x] Records remain in MySQL after restarting the application.
- [x] Invalid menu choices and invalid input do not crash the program.
- [x] Database connection errors produce a clear message.

## 12. GitHub and Submission

Suggested repository name: `HospitalManagementSystem`

Suggested initial commit:

```text
Create Hospital Management System project structure
```

Exclude compiled output (`bin/`), local database credentials, and any machine-specific `.vscode/settings.json` path overrides (if they contain local JDK paths) via `.gitignore`.

Before submission, include:

- Project source code
- `schema.sql`
- VS Code setup and PowerShell run instructions
- Screenshots of console output
- Feature testing checklist
- Short project explanation and OOP concepts used

## 13. Project Boundary

The first version should remain a small college-level console application. Do not add online appointment booking, a website, mobile app, payment gateway, live patient monitoring, or real medical records unless those features are explicitly requested later.

**Final target:** a working Java console application using Core Java, OOP, JDBC, and MySQL that is simple enough to understand, demonstrate, and explain in a college viva.
