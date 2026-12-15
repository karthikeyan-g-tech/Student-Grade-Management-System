package com.studentgrade.model;

import java.util.List;
import java.util.Objects;

/**
 * Encapsulates marks for five subjects and computes total, average, percentage, and grade.
 */
public final class SubjectMarks {

    public static final int SUBJECT_COUNT = 5;
    public static final double MIN_MARK = 0.0;
    public static final double MAX_MARK = 100.0;
    public static final double MAX_TOTAL = SUBJECT_COUNT * MAX_MARK;

    public static final List<String> SUBJECT_NAMES = List.of(
            "Mathematics",
            "Programming",
            "Data Structures",
            "Database Systems",
            "Computer Networks"
    );

    private final double subject1;
    private final double subject2;
    private final double subject3;
    private final double subject4;
    private final double subject5;

    public SubjectMarks(double subject1, double subject2, double subject3, double subject4, double subject5) {
        this.subject1 = validateMark(subject1, SUBJECT_NAMES.get(0));
        this.subject2 = validateMark(subject2, SUBJECT_NAMES.get(1));
        this.subject3 = validateMark(subject3, SUBJECT_NAMES.get(2));
        this.subject4 = validateMark(subject4, SUBJECT_NAMES.get(3));
        this.subject5 = validateMark(subject5, SUBJECT_NAMES.get(4));
    }

    private static double validateMark(double mark, String subjectName) {
        if (Double.isNaN(mark) || Double.isInfinite(mark)) {
            throw new ValidationException(subjectName + " mark must be a valid number.");
        }
        if (mark < MIN_MARK || mark > MAX_MARK) {
            throw new ValidationException(subjectName + " mark must be between 0 and 100.");
        }
        return roundTwoDecimals(mark);
    }

    private static double roundTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    public double getSubject1() {
        return subject1;
    }

    public double getSubject2() {
        return subject2;
    }

    public double getSubject3() {
        return subject3;
    }

    public double getSubject4() {
        return subject4;
    }

    public double getSubject5() {
        return subject5;
    }

    public double getTotal() {
        return roundTwoDecimals(subject1 + subject2 + subject3 + subject4 + subject5);
    }

    public double getAverage() {
        return roundTwoDecimals(getTotal() / SUBJECT_COUNT);
    }

    public double getPercentage() {
        return roundTwoDecimals((getTotal() / MAX_TOTAL) * 100.0);
    }

    public GradeScale getGradeScale() {
        return GradeScale.fromPercentage(getPercentage());
    }

    public String getGrade() {
        return getGradeScale().getLabel();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SubjectMarks that)) return false;
        return Double.compare(subject1, that.subject1) == 0
                && Double.compare(subject2, that.subject2) == 0
                && Double.compare(subject3, that.subject3) == 0
                && Double.compare(subject4, that.subject4) == 0
                && Double.compare(subject5, that.subject5) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(subject1, subject2, subject3, subject4, subject5);
    }
}
