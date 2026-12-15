# Student Grade Management System

A desktop **Student Grade Management System** built with **Java 25**, **JavaFX**, **Maven**, and **SQLite (JDBC)** using clean Object-Oriented Programming (OOP) and layered architecture.

## Features

- **Add Student**: Create student records with ID, full name, department, semester (1–8), and marks for five subjects (`Mathematics`, `Programming`, `Data Structures`, `Database Systems`, `Computer Networks`).
- **View All Students**: Interactive JavaFX `TableView` displaying all students, subject marks, calculated total, average, percentage, and color-coded letter grade badges.
- **Update Student Records**: Select any student from the table to edit details and marks while preserving primary key integrity.
- **Delete Student Records**: Delete selected records with a confirmation prompt.
- **Automated Calculations & Grading**: Automatically computes total (out of 500), average, percentage, and assigns grades (`A+`, `A`, `B`, `C`, `D`, `F`) both in live form preview and upon persistence.
- **Live Search**: Filter students in real time by Student ID or Name.
- **Automatic SQLite Initialization & Sample Data**: Automatically creates `data/student_grades.db`, initializes the `students` table, and seeds 6 sample student records when the database is empty.
- **Error Handling**: Validates empty fields, numeric mark bounds (`0`–`100`), semester range (`1`–`8`), duplicate student IDs, and SQLite database exceptions.

## Project Architecture

```text
src/
├── main/
│   ├── java/com/studentgrade/
│   │   ├── Launcher.java                       # Classpath entry point
│   │   ├── model/
│   │   │   ├── GradeScale.java                 # Grading scale enum & mapping logic
│   │   │   ├── SubjectMarks.java               # Five-subject marks & metric calculations
│   │   │   ├── Student.java                    # Student domain entity & validation
│   │   │   └── ValidationException.java        # Input/domain validation exception
│   │   ├── database/
│   │   │   ├── DatabaseManager.java            # SQLite connection & schema auto-creation
│   │   │   ├── StudentRepository.java          # Repository interface
│   │   │   ├── SqliteStudentRepository.java    # JDBC CRUD & sample data seeding
│   │   │   └── DatabaseException.java          # Persistence exception wrapper
│   │   ├── service/
│   │   │   ├── StudentService.java             # Business rules & summary computation
│   │   │   └── StudentSummary.java             # Summary KPI record
│   │   ├── controller/
│   │   │   └── StudentController.java          # Event handling, table binding, validation
│   │   └── ui/
│   │       ├── StudentGradeApp.java            # JavaFX Application class
│   │       └── StudentGradeView.java           # JavaFX layout, TableView & form components
│   └── resources/com/studentgrade/ui/
│       └── styles.css                          # Application stylesheet
└── test/
    └── java/com/studentgrade/
        ├── StudentModelTest.java               # Grade scale, marks & validation unit tests
        └── StudentServiceCrudTest.java         # SQLite JDBC CRUD & search integration tests
```

## Grading Scale

| Percentage | Grade | Description |
|------------|-------|-------------|
| 90% – 100% | A+    | Outstanding |
| 80% – 89%  | A     | Excellent   |
| 70% – 79%  | B     | Very Good   |
| 60% – 69%  | C     | Good        |
| 50% – 59%  | D     | Pass        |
| Below 50%  | F     | Fail        |

## Prerequisites

- **Java Development Kit (JDK) 25**
- **Maven 3.9+** (or use the included Maven Wrapper `./mvnw` / `mvnw.cmd`)

## Setup & Execution

### 1. Compile and Run Tests

Using the included Maven Wrapper on Windows:

```powershell
.\mvnw.cmd test
```

Or with system Maven (`mvn`):

```bash
mvn test
```

### 2. Run the JavaFX Application

Using the included Maven Wrapper on Windows:

```powershell
.\mvnw.cmd javafx:run
```

On macOS/Linux:

```bash
./mvnw javafx:run
```

Or with system Maven:

```bash
mvn javafx:run
```

On the first run, the application automatically creates `data/student_grades.db` in the project directory and populates six sample student records.
