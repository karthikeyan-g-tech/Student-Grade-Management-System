package com.studentgrade.model;

import java.util.Objects;

/**
 * Represents a student record including academic profile, five subject marks, and computed grade metrics.
 */
public class Student {

    private String studentId;
    private String name;
    private String department;
    private int semester;
    private SubjectMarks marks;

    public Student(String studentId, String name, String department, int semester, SubjectMarks marks) {
        setStudentId(studentId);
        setName(name);
        setDepartment(department);
        setSemester(semester);
        setMarks(marks);
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new ValidationException("Student ID is required.");
        }
        String trimmed = studentId.trim();
        if (!trimmed.matches("[A-Za-z0-9_-]{2,20}")) {
            throw new ValidationException("Student ID must be 2-20 characters (letters, numbers, '-' or '_').");
        }
        this.studentId = trimmed;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new ValidationException("Student name is required.");
        }
        String trimmed = name.trim();
        if (trimmed.length() < 2 || trimmed.length() > 100) {
            throw new ValidationException("Student name must be between 2 and 100 characters.");
        }
        this.name = trimmed;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        if (department == null || department.trim().isEmpty()) {
            throw new ValidationException("Department is required.");
        }
        this.department = department.trim();
    }

    public int getSemester() {
        return semester;
    }

    public void setSemester(int semester) {
        if (semester < 1 || semester > 8) {
            throw new ValidationException("Semester must be between 1 and 8.");
        }
        this.semester = semester;
    }

    public SubjectMarks getMarks() {
        return marks;
    }

    public void setMarks(SubjectMarks marks) {
        if (marks == null) {
            throw new ValidationException("Subject marks are required.");
        }
        this.marks = marks;
    }

    public double getSubject1() {
        return marks.getSubject1();
    }

    public double getSubject2() {
        return marks.getSubject2();
    }

    public double getSubject3() {
        return marks.getSubject3();
    }

    public double getSubject4() {
        return marks.getSubject4();
    }

    public double getSubject5() {
        return marks.getSubject5();
    }

    public double getTotalMarks() {
        return marks.getTotal();
    }

    public double getAverageMarks() {
        return marks.getAverage();
    }

    public double getPercentage() {
        return marks.getPercentage();
    }

    public String getGrade() {
        return marks.getGrade();
    }

    public GradeScale getGradeScale() {
        return marks.getGradeScale();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Student student)) return false;
        return Objects.equals(studentId, student.studentId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(studentId);
    }

    @Override
    public String toString() {
        return "Student{" +
                "studentId='" + studentId + '\'' +
                ", name='" + name + '\'' +
                ", department='" + department + '\'' +
                ", semester=" + semester +
                ", percentage=" + getPercentage() +
                ", grade='" + getGrade() + '\'' +
                '}';
    }
}
