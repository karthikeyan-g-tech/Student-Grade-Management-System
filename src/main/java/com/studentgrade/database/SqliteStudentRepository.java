package com.studentgrade.database;

import com.studentgrade.model.Student;
import com.studentgrade.model.SubjectMarks;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * SQLite JDBC implementation of {@link StudentRepository}.
 */
public class SqliteStudentRepository implements StudentRepository {

    private static final String SELECT_COLUMNS = """
            SELECT student_id, name, department, semester,
                   subject1, subject2, subject3, subject4, subject5
            FROM students
            """;

    private final DatabaseManager databaseManager;

    public SqliteStudentRepository(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    @Override
    public List<Student> findAll() {
        String sql = SELECT_COLUMNS + " ORDER BY student_id COLLATE NOCASE ASC";
        List<Student> students = new ArrayList<>();
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                students.add(mapRow(rs));
            }
            return students;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to load student records from database.", e);
        }
    }

    @Override
    public Optional<Student> findById(String studentId) {
        String sql = SELECT_COLUMNS + " WHERE LOWER(student_id) = LOWER(?)";
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, studentId);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to fetch student with ID: " + studentId, e);
        }
    }

    @Override
    public List<Student> searchByIdOrName(String query) {
        if (query == null || query.trim().isEmpty()) {
            return findAll();
        }
        String pattern = "%" + query.trim() + "%";
        String sql = SELECT_COLUMNS + """
                 WHERE student_id LIKE ? COLLATE NOCASE
                    OR name LIKE ? COLLATE NOCASE
                 ORDER BY student_id COLLATE NOCASE ASC
                """;
        List<Student> students = new ArrayList<>();
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, pattern);
            statement.setString(2, pattern);
            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    students.add(mapRow(rs));
                }
            }
            return students;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to search students for query: " + query, e);
        }
    }

    @Override
    public void insert(Student student) {
        String sql = """
                INSERT INTO students (
                    student_id, name, department, semester,
                    subject1, subject2, subject3, subject4, subject5,
                    total, average, percentage, grade, updated_at
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)
                """;
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindStudentParameters(statement, student);
            statement.executeUpdate();
        } catch (SQLException e) {
            if (isConstraintViolation(e)) {
                throw new DatabaseException("A student with ID '" + student.getStudentId() + "' already exists.", e);
            }
            throw new DatabaseException("Failed to insert student record.", e);
        }
    }

    @Override
    public void update(Student student) {
        String sql = """
                UPDATE students
                SET name = ?,
                    department = ?,
                    semester = ?,
                    subject1 = ?,
                    subject2 = ?,
                    subject3 = ?,
                    subject4 = ?,
                    subject5 = ?,
                    total = ?,
                    average = ?,
                    percentage = ?,
                    grade = ?,
                    updated_at = CURRENT_TIMESTAMP
                WHERE student_id = ?
                """;
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, student.getName());
            statement.setString(2, student.getDepartment());
            statement.setInt(3, student.getSemester());
            statement.setDouble(4, student.getSubject1());
            statement.setDouble(5, student.getSubject2());
            statement.setDouble(6, student.getSubject3());
            statement.setDouble(7, student.getSubject4());
            statement.setDouble(8, student.getSubject5());
            statement.setDouble(9, student.getTotalMarks());
            statement.setDouble(10, student.getAverageMarks());
            statement.setDouble(11, student.getPercentage());
            statement.setString(12, student.getGrade());
            statement.setString(13, student.getStudentId());

            int affected = statement.executeUpdate();
            if (affected == 0) {
                throw new DatabaseException("Student record '" + student.getStudentId() + "' was not found for update.");
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to update student record.", e);
        }
    }

    @Override
    public boolean deleteById(String studentId) {
        String sql = "DELETE FROM students WHERE student_id = ?";
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, studentId);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to delete student record with ID: " + studentId, e);
        }
    }

    @Override
    public boolean existsById(String studentId) {
        String sql = "SELECT 1 FROM students WHERE LOWER(student_id) = LOWER(?) LIMIT 1";
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, studentId);
            try (ResultSet rs = statement.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to verify student existence.", e);
        }
    }

    @Override
    public int count() {
        String sql = "SELECT COUNT(*) FROM students";
        try (Connection connection = databaseManager.getConnection();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new DatabaseException("Failed to count student records.", e);
        }
    }

    @Override
    public void seedSampleDataIfEmpty() {
        if (count() > 0) {
            return;
        }
        List<Student> samples = List.of(
                new Student("STU-101", "Aarav Sharma", "Computer Science", 5,
                        new SubjectMarks(94, 96, 91, 89, 93)),
                new Student("STU-102", "Maya Lin", "Software Engineering", 4,
                        new SubjectMarks(85, 88, 82, 84, 86)),
                new Student("STU-103", "Liam O'Connor", "Information Technology", 6,
                        new SubjectMarks(76, 74, 79, 72, 75)),
                new Student("STU-104", "Sofia Rodriguez", "Data Science", 3,
                        new SubjectMarks(64, 68, 61, 66, 63)),
                new Student("STU-105", "Noah Patel", "Computer Science", 2,
                        new SubjectMarks(54, 52, 58, 55, 51)),
                new Student("STU-106", "Elena Petrova", "Cybersecurity", 7,
                        new SubjectMarks(42, 45, 39, 48, 44))
        );
        for (Student sample : samples) {
            insert(sample);
        }
    }

    private void bindStudentParameters(PreparedStatement statement, Student student) throws SQLException {
        statement.setString(1, student.getStudentId());
        statement.setString(2, student.getName());
        statement.setString(3, student.getDepartment());
        statement.setInt(4, student.getSemester());
        statement.setDouble(5, student.getSubject1());
        statement.setDouble(6, student.getSubject2());
        statement.setDouble(7, student.getSubject3());
        statement.setDouble(8, student.getSubject4());
        statement.setDouble(9, student.getSubject5());
        statement.setDouble(10, student.getTotalMarks());
        statement.setDouble(11, student.getAverageMarks());
        statement.setDouble(12, student.getPercentage());
        statement.setString(13, student.getGrade());
    }

    private Student mapRow(ResultSet rs) throws SQLException {
        SubjectMarks marks = new SubjectMarks(
                rs.getDouble("subject1"),
                rs.getDouble("subject2"),
                rs.getDouble("subject3"),
                rs.getDouble("subject4"),
                rs.getDouble("subject5")
        );
        return new Student(
                rs.getString("student_id"),
                rs.getString("name"),
                rs.getString("department"),
                rs.getInt("semester"),
                marks
        );
    }

    private boolean isConstraintViolation(SQLException e) {
        String message = e.getMessage();
        return e.getErrorCode() == 19
                || (message != null && message.toUpperCase().contains("UNIQUE"));
    }
}
