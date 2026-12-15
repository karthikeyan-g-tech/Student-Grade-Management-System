package com.studentgrade.service;

import com.studentgrade.database.StudentRepository;
import com.studentgrade.model.Student;
import com.studentgrade.model.ValidationException;

import java.util.Comparator;
import java.util.List;

/**
 * Application service coordinating validation, grade computation, and repository persistence.
 */
public class StudentService {

    private final StudentRepository repository;

    public StudentService(StudentRepository repository) {
        this.repository = repository;
    }

    public void initializeSampleData() {
        repository.seedSampleDataIfEmpty();
    }

    public List<Student> getAllStudents() {
        return repository.findAll();
    }

    public List<Student> searchStudents(String query) {
        return repository.searchByIdOrName(query);
    }

    public void addStudent(Student student) {
        if (student == null) {
            throw new ValidationException("Student details cannot be empty.");
        }
        if (repository.existsById(student.getStudentId())) {
            throw new ValidationException("Student ID '" + student.getStudentId() + "' already exists.");
        }
        repository.insert(student);
    }

    public void updateStudent(Student student) {
        if (student == null) {
            throw new ValidationException("Student details cannot be empty.");
        }
        if (!repository.existsById(student.getStudentId())) {
            throw new ValidationException("No student found with ID '" + student.getStudentId() + "'.");
        }
        repository.update(student);
    }

    public void deleteStudent(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new ValidationException("Select a student to delete.");
        }
        boolean deleted = repository.deleteById(studentId.trim());
        if (!deleted) {
            throw new ValidationException("Student '" + studentId + "' could not be found.");
        }
    }

    public StudentSummary computeSummary(List<Student> students) {
        if (students == null || students.isEmpty()) {
            return new StudentSummary(0, 0.0, 0.0, "-", 0.0);
        }

        double totalPercentage = 0.0;
        long passingCount = 0;
        for (Student student : students) {
            totalPercentage += student.getPercentage();
            if (student.getGradeScale().isPassing()) {
                passingCount++;
            }
        }

        Student topStudent = students.stream()
                .max(Comparator.comparingDouble(Student::getPercentage))
                .orElse(students.getFirst());

        double avgPercentage = roundTwoDecimals(totalPercentage / students.size());
        double passRate = roundTwoDecimals((passingCount * 100.0) / students.size());

        return new StudentSummary(
                students.size(),
                avgPercentage,
                topStudent.getPercentage(),
                topStudent.getName(),
                passRate
        );
    }

    private static double roundTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
