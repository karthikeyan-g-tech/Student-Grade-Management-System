package com.studentgrade;

import com.studentgrade.model.GradeScale;
import com.studentgrade.model.Student;
import com.studentgrade.model.SubjectMarks;
import com.studentgrade.model.ValidationException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StudentModelTest {

    @Test
    void calculatesTotalAveragePercentageAndGradesCorrectly() {
        SubjectMarks topMarks = new SubjectMarks(95, 92, 90, 94, 91);
        assertEquals(462.0, topMarks.getTotal());
        assertEquals(92.4, topMarks.getAverage());
        assertEquals(92.4, topMarks.getPercentage());
        assertEquals("A+", topMarks.getGrade());

        assertEquals(GradeScale.A, GradeScale.fromPercentage(80.0));
        assertEquals(GradeScale.B, GradeScale.fromPercentage(75.5));
        assertEquals(GradeScale.C, GradeScale.fromPercentage(60.0));
        assertEquals(GradeScale.D, GradeScale.fromPercentage(50.0));
        assertEquals(GradeScale.F, GradeScale.fromPercentage(49.99));
    }

    @Test
    void rejectsInvalidMarksAndInvalidStudentFields() {
        assertThrows(ValidationException.class, () -> new SubjectMarks(101, 80, 80, 80, 80));
        assertThrows(ValidationException.class, () -> new SubjectMarks(80, -1, 80, 80, 80));
        assertThrows(ValidationException.class, () -> new SubjectMarks(Double.NaN, 80, 80, 80, 80));

        SubjectMarks validMarks = new SubjectMarks(70, 75, 80, 85, 90);
        assertThrows(ValidationException.class, () -> new Student("", "Alice", "CS", 3, validMarks));
        assertThrows(ValidationException.class, () -> new Student("STU-1", "", "CS", 3, validMarks));
        assertThrows(ValidationException.class, () -> new Student("STU-1", "Alice", "", 3, validMarks));
        assertThrows(ValidationException.class, () -> new Student("STU-1", "Alice", "CS", 0, validMarks));
        assertThrows(ValidationException.class, () -> new Student("STU-1", "Alice", "CS", 9, validMarks));
    }
}
