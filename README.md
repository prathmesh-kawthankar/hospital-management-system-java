# Hospital Management System

A menu-driven **Java console-based application** built with **Core Java (JDK 25), Object-Oriented Programming (OOP), JDBC, and MySQL 8.x**. Designed as a clean, beginner-friendly college mini project to manage patients, doctors, appointments, and bills from the terminal.

> This is strictly a console application — it does **not** use a website, web framework, Spring Boot, JSP, Servlets, or Swing GUI.

---

## 1. Project Objectives

- Provide a simple, menu-driven text interface for hospital staff.
- Register, search, update, and delete **patient** records.
- Maintain **doctor** profiles and consultation fees.
- Book, view, update, change status of, and cancel **appointments** for existing patients and doctors.
- Generate, view, search, and update **bills** with exact monetary calculations.
- Display a live **Hospital Summary** queried directly from MySQL.
- Persist all data in MySQL 8.x so records remain available across restarts.
- Keep the code modular, layered, and easy to explain during a college viva.

---

## 2. Features

- **Patient Management:** Add, View All, Search by ID, Update (press Enter to keep existing values), Delete (with `y/n` confirmation and foreign-key protection).
- **Doctor Management:** Add, View All, Search by ID, Update (press Enter to keep existing values), Delete (with `y/n` confirmation and foreign-key protection).
- **Appointment Management:** Book (validates patient & doctor exist; blank status defaults to `BOOKED`), View All, Search by ID, Update Details, Update Status (`BOOKED`, `COMPLETED`, `CANCELLED`), Cancel (with `y/n` confirmation).
- **Billing Management:** Generate Bill (validates patient exists; blank additional charges default to `0.00`; total automatically computed using `BigDecimal`), View All, Search by ID, View Bills by Patient ID, Update Bill (recalculates total automatically).
- **Hospital Summary:** Displays real-time database counts (`SELECT COUNT(*)`) for patients, doctors, appointments, and bills.

---

## 3. Technologies Used

| Layer / Tool | Technology |
|---|---|
| Language | Core Java (**JDK 25**) |
| Design | OOP (encapsulation, constructors, modular layered architecture) |
| Collections | `ArrayList` / `List`, `Set` |
| Date / Time | `java.time.LocalDate`, `java.time.LocalTime` |
| Money | `java.math.BigDecimal` (avoids `float`/`double` rounding errors) |
| Database | **MySQL 8.x** (`InnoDB`, `utf8mb4`) |
| Connectivity | **JDBC** (`mysql-connector-j` 8.4.0) with `PreparedStatement` and try-with-resources |
| Console Input | `java.util.Scanner` (wrapped in `InputValidator`) |
| IDE / Terminal | Visual Studio Code (Extension Pack for Java) + integrated PowerShell |
| Version Control | Git |

---

## 4. Software Prerequisites

- **Windows 11**
- **JDK 25** (`java` and `javac` installed; verify with `java -version` and `javac -version`)
- **MySQL Server 8.x** (tested on MySQL 8.0.45) running on `localhost:3306`
- **Visual Studio Code** with **Extension Pack for Java** (`vscjava.vscode-java-pack`)
- **MySQL Connector/J 8.4.0** JAR (`lib/mysql-connector-j.jar` — downloaded locally, not committed to Git; see Section 8)
- **Git** (optional, for version control)

---

## 5. Actual Project Folder Structure

```text
hospital management/
|-- .gitignore
|-- db.properties.example
|-- db.properties              (local only, ignored by Git)
|-- PROJECT_PLAN.md
|-- README.md
|-- .vscode/
|   |-- launch.json
|   `-- settings.json          (local JDK path, ignored by Git)
|-- database/
|   |-- schema.sql
|   `-- sample_data.sql
|-- lib/
|   `-- mysql-connector-j.jar  (downloaded locally, ignored by Git)
|-- bin/                       (compiled .class files, ignored by Git)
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

### Architecture Flow

```text
Main.java --> ConsoleMenu --> InputValidator (Scanner input)
                   |
                   +--> PatientService ------> PatientDAO ----+
                   +--> DoctorService -------> DoctorDAO -----+
                   +--> AppointmentService --> AppointmentDAO +--> DBConnection --> MySQL 8.x
                   +--> BillService ---------> BillDAO -------+
```

- **Model (`model/`):** Plain Java objects representing table rows.
- **DAO (`dao/`):** All SQL queries using `PreparedStatement` and try-with-resources.
- **Service (`service/`):** Validation, business rules, and friendly exception translation.
- **DB (`db/`):** Loads credentials from `db.properties` and opens JDBC connections.
- **Util (`util/`):** `InputValidator` handles safe console input; `ConsoleMenu` manages menus without containing any SQL.

---

## 6. Database Setup (MySQL 8.x)

Ensure your MySQL 8.x server is running on `localhost:3306`, then run these commands in **VS Code's integrated PowerShell terminal** from the project root:

```powershell
# 1. Create database and all 4 tables
Get-Content database/schema.sql -Raw | mysql -u <YOUR_MYSQL_USERNAME> -p

# 2. Load fictional sample data (run ONCE on a newly created empty database)
Get-Content database/sample_data.sql -Raw | mysql -u <YOUR_MYSQL_USERNAME> -p
```

Expected initial sample counts:
- `patients`: `4`
- `doctors`: `3`
- `appointments`: `4`
- `bills`: `3`

> All sample records in `database/sample_data.sql` are fictional and for academic demonstration only. Never store real patient or medical data in this project.

---

## 7. Database Tables and Relationships

Database name: **`hospital_management_system`** (`utf8mb4` / `utf8mb4_0900_ai_ci`, `InnoDB`).

### Relationships

- `patients (1)` ─── `< (N)` `appointments` (`fk_appointments_patient`: `ON UPDATE CASCADE`, `ON DELETE RESTRICT`)
- `doctors  (1)` ─── `< (N)` `appointments` (`fk_appointments_doctor`: `ON UPDATE CASCADE`, `ON DELETE RESTRICT`)
- `patients (1)` ─── `< (N)` `bills` (`fk_bills_patient`: `ON UPDATE CASCADE`, `ON DELETE RESTRICT`)

### Table Schemas

#### `patients`
| Column | Type | Constraints |
|---|---|---|
| `patient_id` | `INT` | `PRIMARY KEY`, `AUTO_INCREMENT` |
| `full_name` | `VARCHAR(100)` | `NOT NULL` |
| `age` | `INT` | `NOT NULL`, `CHECK (age >= 0 AND age <= 150)` |
| `gender` | `VARCHAR(20)` | `NOT NULL` |
| `phone` | `VARCHAR(20)` | `NOT NULL` |
| `address` | `VARCHAR(255)` | `NULL` (optional) |
| `blood_group` | `VARCHAR(5)` | `NULL` (optional) |

#### `doctors`
| Column | Type | Constraints |
|---|---|---|
| `doctor_id` | `INT` | `PRIMARY KEY`, `AUTO_INCREMENT` |
| `full_name` | `VARCHAR(100)` | `NOT NULL` |
| `specialization` | `VARCHAR(100)` | `NOT NULL` |
| `phone` | `VARCHAR(20)` | `NOT NULL` |
| `consultation_fee` | `DECIMAL(10,2)` | `NOT NULL`, `CHECK (consultation_fee >= 0)` |

#### `appointments`
| Column | Type | Constraints |
|---|---|---|
| `appointment_id` | `INT` | `PRIMARY KEY`, `AUTO_INCREMENT` |
| `patient_id` | `INT` | `NOT NULL`, `FOREIGN KEY -> patients(patient_id)` |
| `doctor_id` | `INT` | `NOT NULL`, `FOREIGN KEY -> doctors(doctor_id)` |
| `appointment_date` | `DATE` | `NOT NULL` |
| `appointment_time` | `TIME` | `NOT NULL` |
| `status` | `VARCHAR(20)` | `NOT NULL`, `DEFAULT 'BOOKED'`, `CHECK (status IN ('BOOKED', 'COMPLETED', 'CANCELLED'))` |

#### `bills`
| Column | Type | Constraints |
|---|---|---|
| `bill_id` | `INT` | `PRIMARY KEY`, `AUTO_INCREMENT` |
| `patient_id` | `INT` | `NOT NULL`, `FOREIGN KEY -> patients(patient_id)` |
| `consultation_fee` | `DECIMAL(10,2)` | `NOT NULL`, `CHECK (consultation_fee >= 0)` |
| `additional_charges` | `DECIMAL(10,2)` | `NOT NULL`, `DEFAULT 0.00`, `CHECK (additional_charges >= 0)` |
| `total_amount` | `DECIMAL(10,2)` | `NOT NULL`, `CHECK (total_amount >= 0)` |
| `bill_date` | `DATE` | `NOT NULL` |

---

## 8. MySQL Connector/J & `db.properties` Configuration

1. **JDBC Driver (Download Locally):**
   MySQL Connector/J is **not** bundled in this public repository due to third-party licensing (GPLv2 with Universal FOSS Exception). Download **MySQL Connector/J 8.4.0** from Maven Central and place it at `lib/mysql-connector-j.jar`:

   - **Direct Maven Central URL:** `https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.4.0/mysql-connector-j-8.4.0.jar`
   - **Or via PowerShell from the project root:**

     ```powershell
     New-Item -ItemType Directory -Path lib -Force | Out-Null
     Invoke-WebRequest -Uri "https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.4.0/mysql-connector-j-8.4.0.jar" -OutFile "lib/mysql-connector-j.jar"
     ```

   This JAR is ignored by `.gitignore` and automatically picked up by VS Code via `.vscode/settings.json` (`"java.project.referencedLibraries": ["lib/**/*.jar"]`).
2. **Database Credentials (kept out of Git):**
   Copy the provided template [db.properties.example](db.properties.example) to a local `db.properties` file:

   ```powershell
   Copy-Item db.properties.example db.properties
   ```

   Open `db.properties` and replace `YOUR_MYSQL_PASSWORD` with your actual local MySQL password:

   ```properties
   db.host=localhost
   db.port=3306
   db.name=hospital_management_system
   db.username=YOUR_MYSQL_USERNAME
   db.password=YOUR_MYSQL_PASSWORD
   ```

   > **Security:** `.gitignore` excludes `db.properties`, `config.properties`, `.env`, `bin/`, `*.class`, and machine-specific `.vscode/settings.json`. Never commit real credentials or passwords to GitHub.

---

## 9. How to Compile and Run (VS Code + PowerShell + JDK 25)

### Compile all Java files

Open VS Code's integrated PowerShell terminal (`` Ctrl+` ``) in the project root:

```powershell
javac -Xlint:all -d bin -cp "lib/mysql-connector-j.jar" (Get-ChildItem -Recurse -Filter *.java -Path src | ForEach-Object { $_.FullName })
```

> **Windows PATH Tip:** If bare `java` or `javac` hangs due to an Oracle `javapath` entry ahead of JDK 25 in `PATH`, call JDK 25 directly:
> ```powershell
> & "<PATH_TO_JDK_25>\bin\javac.exe" -Xlint:all -d bin -cp "lib/mysql-connector-j.jar" (Get-ChildItem -Recurse -Filter *.java -Path src | ForEach-Object { $_.FullName })
> ```

### Test the JDBC connection

```powershell
java -cp "bin;lib/mysql-connector-j.jar" com.hospital.db.DBConnection
```

### Run the application

**From VS Code integrated PowerShell terminal** (use `;` as the classpath separator on Windows):

```powershell
java -cp "bin;lib/mysql-connector-j.jar" com.hospital.Main
```

**Or using VS Code UI:**
- Open `src/com/hospital/Main.java` and click **`Run`** above `main`, or press **`Ctrl+F5`**.
- To debug: set a breakpoint (`F9`) and press **`F5`**. `.vscode/launch.json` sets `"console": "integratedTerminal"` so `Scanner` input works during debugging.

---

## 10. User Guide — Main Menu & Submenus

### Main Menu
```text
1. Patient Management
2. Doctor Management
3. Appointment Management
4. Billing Management
5. View Hospital Summary
0. Exit
```

- **1. Patient Management:** `1. Add`, `2. View All`, `3. Search by ID`, `4. Update`, `5. Delete`, `0. Back`.
- **2. Doctor Management:** `1. Add`, `2. View All`, `3. Search by ID`, `4. Update`, `5. Delete`, `0. Back`.
- **3. Appointment Management:** `1. Book`, `2. View All`, `3. Search by ID`, `4. Update Details`, `5. Update Status`, `6. Cancel`, `0. Back`.
- **4. Billing Management:** `1. Generate Bill`, `2. View All`, `3. Search by ID`, `4. View Bills by Patient ID`, `5. Update Bill`, `0. Back`.
- **5. View Hospital Summary:** Displays total patients, doctors, appointments, and bills from MySQL.
- **0. Exit:** Closes the application cleanly.

When updating records, press **Enter** at any field prompt to keep the existing value. Delete and cancel actions ask for `y/n` confirmation.

---

## 11. Sample Console Output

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
Enter your choice: 5

========================================
           HOSPITAL SUMMARY
========================================
Total Patients     : 4
Total Doctors      : 3
Total Appointments : 4
Total Bills        : 3
========================================
```

```text
--- Patient Management ---
1. Add Patient
2. View All Patients
3. Search Patient by ID
4. Update Patient
5. Delete Patient
0. Back to Main Menu
Enter your choice: 2

[All Patients]
Patient [ID=1, Name=Rohan Kulkarni, Age=34, Gender=Male, Phone=9000000001, Address=12 Sample Lane, Pune, Blood Group=O+]
Patient [ID=2, Name=Ananya Sharma, Age=28, Gender=Female, Phone=9000000002, Address=45 Demo Avenue, Mumbai, Blood Group=A+]
Patient [ID=3, Name=Kabir Verma, Age=9, Gender=Male, Phone=9000000003, Address=78 Example Road, Nashik, Blood Group=B+]
Patient [ID=4, Name=Meera Joshi, Age=52, Gender=Female, Phone=9000000004, Address=N/A, Blood Group=N/A]
Total patients: 4
```

*(For college submission, capture screenshots directly from your VS Code integrated PowerShell terminal running the app.)*

---

## 12. Input Validation & Error Handling

- **Safe Console Input (`InputValidator`):** Reads full lines via `scanner.nextLine()` and parses integers, `BigDecimal`, `LocalDate` (`YYYY-MM-DD`), and `LocalTime` (`HH:MM` or `HH:MM:SS`), preventing `InputMismatchException` crashes and leftover newline bugs. Handles closed input streams (EOF) cleanly.
- **Patients (`PatientService`):** Required trimmed name (≤100), gender (≤20), age `0–150`, phone (`7–15` digits with optional `+`, spaces, hyphens; ≤20), optional address (≤255), optional blood group (`A+`, `A-`, `B+`, `B-`, `AB+`, `AB-`, `O+`, `O-`, auto-uppercased).
- **Doctors (`DoctorService`):** Required trimmed name (≤100), specialization (≤100), phone (`7–15` digits), consultation fee (`>= 0`, `<= 99999999.99`, max 2 decimal places).
- **Appointments (`AppointmentService`):** Positive IDs, valid date/time, referenced patient and doctor verified in MySQL before booking/updating, status restricted to `BOOKED`, `COMPLETED`, `CANCELLED` (blank defaults to `BOOKED` on booking).
- **Bills (`BillService`):** Positive IDs, referenced patient verified before generating/updating, non-negative `BigDecimal` amounts (`<= 99999999.99`, max 2 decimal places), blank additional charges default to `0.00`, `total_amount` is always calculated as `consultation_fee + additional_charges`.
- **Database & FK Errors:** `ConsoleMenu.runAction()` catches `IllegalArgumentException` (`Validation Error`), `IllegalStateException` (`Operation Blocked`, e.g., attempting to delete a patient/doctor referenced by appointments or bills), and `SQLException` (`Database Error`, including unreachable MySQL).
- **SQL Injection Protection:** Every query with user input uses `PreparedStatement` parameters; no string concatenation is used for SQL values.

---

## 13. Testing Summary

All milestones (**M1–M9**) were compiled cleanly on **JDK 25** (`-Xlint:all`: 0 errors, 0 warnings) and verified against live **MySQL 8.0.45**:

- **M1:** Project structure and minimal `Main.java` compiled and executed.
- **M2:** `database/schema.sql` and `database/sample_data.sql` imported and confirmed (`4` patients, `3` doctors, `4` appointments, `3` bills).
- **M3:** JDBC connectivity verified via `DBConnection` reading external `db.properties`.
- **M4 (Patient):** Validation + live CRUD (`20/20` passed) and separate-JVM persistence + cleanup (`3/3` passed).
- **M5 (Doctor):** Validation + live CRUD (`21/21` passed) and separate-JVM persistence + cleanup (`3/3` passed).
- **M6 (Appointment):** Validation + FK checks + booking/updating/status/cancel (`32/32` passed) and separate-JVM persistence + cleanup (`4/4` passed).
- **M7 (Billing):** Validation + exact `BigDecimal` totals + patient-wise listing + update (`29/29` passed) and separate-JVM persistence + cleanup (`8/8` passed).
- **M8 & Hospital Summary:** All submenus, invalid choices, renumbered `5. View Hospital Summary` (`4, 3, 4, 3`), `0. Exit`, and unreachable-DB handling passed.
- **M9 (Comprehensive Final Validation):** Boundary, `BigDecimal` precision (`0.10 + 0.20 = 0.30`), and live FK delete-block tests (`36/36` passed), cross-module restart persistence + cleanup (`10/10` passed), and full interactive menu write/update/cancel/bill/FK-block tests passed. Original sample data counts remained intact (`4, 3, 4, 3`).

---

## 14. OOP Concepts & Viva Notes

- **Encapsulation:** Every model class (`Patient`, `Doctor`, `Appointment`, `Bill`) keeps fields `private` with public constructors, getters, and setters.
- **Separation of Concerns (Layered Architecture):** `model` holds data, `dao` runs JDBC SQL, `service` validates rules, `db` creates connections, and `util` drives console I/O.
- **Constructor Overloading:** Models include no-arg, insert (without auto-generated ID), and full constructors; Services provide default and DAO-injected constructors.
- **Resource Management:** All JDBC `Connection`, `PreparedStatement`, and `ResultSet` objects (and `Scanner` in `Main`) use **try-with-resources** so resources close automatically.
- **Why `BigDecimal` instead of `double`?** Binary floating point introduces errors like `0.1 + 0.2 = 0.30000000000000004`; `BigDecimal` matches SQL `DECIMAL(10,2)` exactly.
- **Why `PreparedStatement`?** Prevents SQL injection, handles data types cleanly, and supports `Statement.RETURN_GENERATED_KEYS`.
- **Why `ON DELETE RESTRICT`?** Prevents accidentally deleting patients or doctors who still have historical appointments or bills.

---

## 15. Known Limitations

- **No `payment_status` column:** The `bills` table in `database/schema.sql` stores `bill_id`, `patient_id`, `consultation_fee`, `additional_charges`, `total_amount`, and `bill_date` only. No payment status field is implemented.
- **Appointment cancellation instead of permanent deletion:** Appointments are cancelled by updating `status` to `'CANCELLED'` rather than permanently deleted, preserving appointment history.
- **Clearing optional patient fields on update:** In the interactive Update Patient prompt, pressing Enter keeps the existing `address`/`blood_group` rather than resetting it back to `NULL`.
- **Simple phone validation:** Checks valid characters (`+`, digits, spaces, hyphens) and `7–15` total digits rather than strict country-specific formatting.

---

## 16. Future Improvements

- Add optional `payment_status` (`PAID` / `UNPAID`) column and tracking in the `bills` table if required.
- Add ability to explicitly clear optional `address`/`blood_group` values to `NULL` from the Update Patient menu.
- Display patient and doctor names alongside IDs in appointment and bill listings (via SQL `JOIN`s).
- Add date-range filtering for appointments and bills, or search patients/doctors by name.
- Add automated JUnit tests and optional CSV/text export of bills and summaries.

---

## 17. Author

- **Author:** `<YOUR_NAME>` *(update before publishing if desired)*
