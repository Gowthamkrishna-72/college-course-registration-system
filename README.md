# College Course Registration System

A modular, object-oriented **Java 25** CLI application for managing university course registration, academic grading, feedback, and student complaints across four distinct roles: **Student**, **Professor**, **Teaching Assistant (TA)**, and **Administrator**.

---

## 1. Project Overview

The College Course Registration System models real-world academic workflows using an **MVC (Model–View–Controller)** architecture combined with **Singleton** and **Factory** design patterns. It persists application state using atomic Java serialization (`ObjectOutputStream` / `ObjectInputStream`) and secures user authentication with **PBKDF2WithHmacSHA256** password hashing, environment-driven administrator credentials, and brute-force login protection.

---

## 2. Problem Statement

Manual or ad-hoc course registration workflows often suffer from:
- Unchecked credit limits and missing prerequisite enforcement.
- Course capacity over-enrollment.
- Lack of role-based access control between students, TAs, professors, and administrators.
- Plaintext credential storage and fragile file persistence.

---

## 3. Project Objectives

- Enforce academic rules automatically (20-credit semester cap, prerequisite completion, batch capacity limits, duplicate course prevention).
- Provide clean role-based CLI menus for Students, Professors, Teaching Assistants, and Administrators.
- Secure authentication with salted PBKDF2 password hashing, rate limiting, and environment-based configuration.
- Persist data reliably using atomic file writes without external database setup overhead.

---

## 4. Main Features

### Student
- View available courses for the current semester.
- Register for courses (validates prerequisites, 20-credit limit, batch capacity, and completion status).
- View weekly class schedule sorted by day, time, and course code.
- Drop registered courses (blocked once grades are assigned).
- Calculate semester **SGPA** and cumulative **CGPA** (`AA=10` down to `FF=0`).
- Submit and view complaints.
- Submit course ratings (`1–5`) and comments for completed courses.
- View course prerequisites.

### Professor
- View assigned courses.
- Update assigned course details (day, timing, credits, prerequisites, batch size, syllabus).
- View enrolled students (ordered by CGPA) and assign grades.
- View student ratings and comments for assigned courses.
- Appoint Teaching Assistants to assigned courses.

### Teaching Assistant (TA)
- View assigned/registered courses.
- View enrolled students and individual student grades.
- Assign grades for courses they are appointed to.

### Administrator
- View, add, and remove courses.
- View registered students and professors.
- Assign professors to courses.
- View pending complaints and resolve them.
- Upgrade students to the next semester (verifies all registered courses have assigned grades).

---

## 5. Additional Features

- **PBKDF2WithHmacSHA256** password hashing with 16-byte random salts and 120,000 iterations.
- **Automatic legacy password migration**: existing plaintext records in older `database.ser` files are transparently upgraded to PBKDF2 hashes on login.
- **Brute-force protection**: configurable max failed login attempts and temporary lockout.
- **Atomic persistence**: writes to a temporary file before replacing the target `.ser` file.
- **Structured file logging**: writes internal diagnostics to `logs/app.log` without exposing stack traces to end users.

---

## 6. Technology Stack

- **Language:** Java (Java SE 25)
- **Architecture:** MVC + Singleton (`DatabaseConnector`, `Administrator`) + Factory (`UserFactory`, `CourseFactory`)
- **Security:** `javax.crypto.SecretKeyFactory` (`PBKDF2WithHmacSHA256`), `java.security.SecureRandom`, constant-time `MessageDigest.isEqual`
- **Persistence:** Java Object Serialization (`database.ser` / configurable `APP_DB_PATH`)
- **Build & Packaging:** `javac`, `jar`, PowerShell (`scripts/*.ps1`), Bash (`scripts/*.sh`)
- **Containerization:** Docker (Eclipse Temurin 25 JDK/JRE Alpine)
- **CI/CD:** GitHub Actions (`.github/workflows/ci.yml`)

---

## 7. System Requirements

- **Java Development Kit (JDK):** JDK 25 or higher
- **Operating System:** Windows 10/11, Linux, or macOS
- **Memory:** 256 MB RAM minimum
- **Disk Space:** 50 MB minimum
- **Optional:** Docker 24+ (for containerized execution)

---

## 8. Architecture Overview

```
Main (Entry Point)
 └── Controller (Auth, Rate Limiting, Input Validation, Role Routing)
      ├── StudentController ───────────► StudentView & Student / Course Models
      ├── ProfessorController ─────────► ProfessorView & Professor / Course Models
      ├── TeachingAssistantController ─► TeachingAssistantView & TeachingAssistant Model
      └── AdministratorController ─────► AdministratorView & Administrator Model
           │
           ▼
   DatabaseConnector (Singleton, Atomic File Persistence)
           │
           ▼
   AppConfig (.env / OS Env) + PasswordUtil (PBKDF2) + AppLogger (logs/app.log)
```

---

## 9. Project Folder Structure

```
college-course-registration-system/
├── .github/
│   └── workflows/
│       └── ci.yml                       # Automated JDK 25 build & test CI
├── scripts/
│   ├── build.ps1 / build.sh             # Compile src/ and package runnable JAR
│   ├── test.ps1  / test.sh              # Compile & run TestRunner suite
│   └── run.ps1   / run.sh               # Build (if needed) and launch CLI
├── src/
│   ├── module-info.java
│   └── com/college/
│       ├── config/AppConfig.java        # .env & environment variable loader
│       ├── controller/                  # CLI controllers (Main, Student, Prof, TA, Admin)
│       ├── database/DatabaseConnector.java
│       ├── enums/                       # Day, Grade, Role, Status
│       ├── exceptions/                  # Domain-specific checked exceptions
│       ├── factory/                     # CourseFactory, UserFactory
│       ├── feedback/Feedback.java       # Generic course rating/comment wrapper
│       ├── main/Main.java               # Application entry point
│       ├── model/                       # User, Student, Professor, TA, Admin, Course, Complaint
│       ├── security/PasswordUtil.java   # PBKDF2 hashing & strength validation
│       ├── util/AppLogger.java          # File logger (logs/app.log)
│       └── view/                        # Console menu views
├── test/
│   └── com/college/TestRunner.java      # Unit & integration test suite
├── .env.example                         # Environment configuration template
├── .gitignore
├── CONTRIBUTING.md
├── Dockerfile
├── OOPs_Assignment_UML-diagram.png      # System UML diagram
├── OOPs_Assignment_UML_Diagram.drawio
├── oops_class_diagram.drawio
├── SECURITY.md
└── README.md
```

---

## 10. Screenshots

*CLI application — UML class diagram is included in [OOPs_Assignment_UML-diagram.png](OOPs_Assignment_UML-diagram.png).*

> Note: Interactive terminal screenshots can be added here after running locally.

---

## 11. Prerequisites

1. Install **JDK 25** (e.g., Oracle JDK 25 or Eclipse Temurin 25).
2. Verify installation:
   ```bash
   java -version
   javac -version
   ```

---

## 12. Installation & Download Instructions

```bash
git clone https://github.com/Gowthamkrishna-72/college-course-registration-system.git
cd college-course-registration-system
```

Or download and extract the release ZIP archive, then `cd` into the extracted directory.

---

## 13. Environment Variable Configuration

Copy `.env.example` to `.env` and customize values before running in production:

```bash
cp .env.example .env
```

| Variable | Description | Default (Dev) |
|---|---|---|
| `APP_ENV` | `development` or `production` | `development` |
| `APP_DB_PATH` | Path to the serialized database file | `database.ser` |
| `APP_ADMIN_EMAIL` | Administrator login identifier | `admin@svnit.ac.in` |
| `APP_ADMIN_PASSWORD` | Administrator password (**required** in `production`) | `admin123` (dev only, warns on startup) |
| `APP_MAX_LOGIN_ATTEMPTS` | Failed logins before temporary lockout | `5` |
| `APP_LOCKOUT_SECONDS` | Lockout duration in seconds | `60` |

> **API Keys:** This application is a self-contained CLI system and does not require external third-party API keys.

---

## 14. Database Configuration & Initialisation

- The application uses local Java serialization (`APP_DB_PATH`, defaulting to `database.ser`).
- No external database server installation is required.
- On first run, if the target `.ser` file does not exist, `DatabaseConnector` automatically initializes an empty database and creates parent directories on save.
- **Backup:** Copy the `.ser` file (e.g., `data/database.ser`) while the application is stopped.

---

## 15. How to Build the Application

### Windows (PowerShell)
```powershell
.\scripts\build.ps1
```

If PowerShell script execution is restricted on your system, compile and package directly:
```powershell
mkdir -Force build\classes | Out-Null
$src = Get-ChildItem -Path src -Recurse -Filter "*.java" | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d build\classes $src
jar --create --file build\college-course-registration.jar --main-class com.college.main.Main -C build\classes .
```

### Linux / macOS
```bash
chmod +x scripts/build.sh
./scripts/build.sh
```

Output JAR: `build/college-course-registration.jar`

---

## 16. How to Run the Application

### Windows (PowerShell)
```powershell
.\scripts\run.ps1
```

### Linux / macOS
```bash
chmod +x scripts/run.sh
./scripts/run.sh
```

### Direct JAR Execution
```bash
java -jar build/college-course-registration.jar
```

---

## 17. How to Use the Application

1. Launch the application and choose **Sign Up** (`2`) to register a Student, Professor, or Teaching Assistant (passwords must be at least 8 characters and include a letter and a number).
2. Choose **Log In** (`1`) and select your role.
3. **Administrator** can log in (role `3`) using `APP_ADMIN_PASSWORD` to create courses, assign professors, resolve complaints, and upgrade student semesters.
4. **Students** can browse semester courses, register (up to 20 credits), view their schedule, drop ungraded courses, check SGPA/CGPA, submit complaints, and rate/comment on completed courses.

---

## 18. How to Run Tests

### Windows (PowerShell)
```powershell
.\scripts\test.ps1
```

Or run directly with `javac` and `java`:
```powershell
mkdir -Force build\test-classes | Out-Null
$testSrc = Get-ChildItem -Path test -Recurse -Filter "*.java" | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -cp build\classes -d build\test-classes $testSrc
java -cp "build\classes;build\test-classes" com.college.TestRunner
```

### Linux / macOS
```bash
chmod +x scripts/test.sh
./scripts/test.sh
```

The test runner (`com.college.TestRunner`) executes in an isolated temporary directory and never modifies your working `database.ser`.

---

## 19. Production & Docker Deployment

Because this is an interactive CLI application (not an HTTP web server), it is best suited for:
- Local/lab workstation execution via the runnable JAR.
- Containerized CLI execution via Docker on a cloud VM or container host.

### Docker Build & Run
```bash
docker build -t college-course-registration .
docker run -it --rm \
  -e APP_ENV=production \
  -e APP_ADMIN_PASSWORD="YourStrongAdminPassword1" \
  -v college_data:/app/data \
  college-course-registration
```

> **Production Checklist:** Set `APP_ENV=production`, configure a strong `APP_ADMIN_PASSWORD`, persist `/app/data` on a mounted volume, and never commit `.env` or `*.ser` files.

---

## 20. Troubleshooting & Common Errors

| Issue | Cause | Solution |
|---|---|---|
| `APP_ADMIN_PASSWORD must be set when APP_ENV=production` | `APP_ENV=production` without `APP_ADMIN_PASSWORD` | Set `APP_ADMIN_PASSWORD` in `.env` or OS environment |
| `Invalid email or password` / lockout message | Wrong credentials or 5+ failed attempts | Wait `APP_LOCKOUT_SECONDS` (default 60s) and retry |
| `javac: invalid flag` or version mismatch | JDK older than Java 25 | Install JDK 25 and ensure it is first on `PATH` |
| `Course is not offered in the current semester` | Course semester differs from student's `currentSemester` | Register for courses matching your current semester |

---

## 21. Security Information

See [SECURITY.md](SECURITY.md) for password hashing details, secret management rules, and vulnerability reporting instructions.

---

## 22. Future Enhancements

- Migrate persistence from Java serialization to an embedded SQLite or PostgreSQL database.
- Add a REST API / web UI layer on top of the existing MVC models.
- Support password reset tokens and email verification.

---

## 23. Contributing Guidelines

See [CONTRIBUTING.md](CONTRIBUTING.md).

---

## 24. License Information

No open-source license has been specified yet. All rights are reserved by the repository owner unless a `LICENSE` file is added.

---

## 25. Author Information

- **Maintainer:** `Gowthamkrishna-72`
- **Repository:** https://github.com/Gowthamkrishna-72/college-course-registration-system
