package com.studentgrade.database;

import com.studentgrade.model.Student;

import java.util.List;
import java.util.Optional;

/**
 * Persistence contract for Student records.
 */
public interface StudentRepository {

    List<Student> findAll();

    Optional<Student> findById(String studentId);

    List<Student> searchByIdOrName(String query);

    void insert(Student student);

    void update(Student student);

    boolean deleteById(String studentId);

    boolean existsById(String studentId);

    int count();

    void seedSampleDataIfEmpty();
}
