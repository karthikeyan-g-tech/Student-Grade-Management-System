package com.studentgrade;

import com.studentgrade.database.DatabaseManager;
import com.studentgrade.database.SqliteStudentRepository;
import com.studentgrade.database.StudentRepository;
import com.studentgrade.model.Student;
import com.studentgrade.model.SubjectMarks;
import com.studentgrade.model.ValidationException;
import com.studentgrade.service.StudentService;
import com.studentgrade.service.StudentSummary;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StudentServiceCrudTest {

    @TempDir
    Path tempDir;

    private StudentService createService(Path dbFile) {
        DatabaseManager manager = new DatabaseManager(dbFile.toString());
        StudentRepository repository = new SqliteStudentRepository(manager);
        return new StudentService(repository);
    }

    @Test
    void createsDatabaseAutomaticallyAndSeedsSampleRecords() {
        Path dbPath = tempDir.resolve("nested/test_grades.db");
        StudentService service = createService(dbPath);
        assertTrue(Files.exists(dbPath), "SQLite database file should be created automatically");

        service.initializeSampleData();
        List<Student> students = service.getAllStudents();
        assertEquals(6, students.size());

        // Calling seed again should not duplicate records
        service.initializeSampleData();
        assertEquals(6, service.getAllStudents().size());
    }

    @Test
    void performsFullCrudAndSearchOperations() {
        Path dbPath = tempDir.resolve("crud_test.db");
        StudentService service = createService(dbPath);

        // Create
        Student newStudent = new Student(
                "STU-900",
                "Zara Khan",
                "Computer Science",
                4,
                new SubjectMarks(88, 92, 85, 90, 95)
        );
        service.addStudent(newStudent);
        assertEquals(1, service.getAllStudents().size());

        // Duplicate ID rejection
        assertThrows(ValidationException.class, () -> service.addStudent(newStudent));

        // Search by ID and by Name
        assertEquals(1, service.searchStudents("STU-900").size());
        assertEquals(1, service.searchStudents("Zara").size());
        assertTrue(service.searchStudents("NonExistent").isEmpty());

        // Update
        Student updated = new Student(
                "STU-900",
                "Zara Khan-Ali",
                "Data Science",
                5,
                new SubjectMarks(70, 72, 74, 76, 78)
        );
        service.updateStudent(updated);

        Student fetched = service.searchStudents("STU-900").getFirst();
        assertEquals("Zara Khan-Ali", fetched.getName());
        assertEquals("Data Science", fetched.getDepartment());
        assertEquals(5, fetched.getSemester());
        assertEquals(370.0, fetched.getTotalMarks());
        assertEquals(74.0, fetched.getAverageMarks());
        assertEquals(74.0, fetched.getPercentage());
        assertEquals("B", fetched.getGrade());

        // Summary metrics
        StudentSummary summary = service.computeSummary(service.getAllStudents());
        assertEquals(1, summary.totalStudents());
        assertEquals(74.0, summary.averagePercentage());
        assertEquals(100.0, summary.passRate());

        // Delete
        service.deleteStudent("STU-900");
        assertTrue(service.getAllStudents().isEmpty());

        // Deleting missing student throws ValidationException
        assertThrows(ValidationException.class, () -> service.deleteStudent("STU-900"));
    }
}
