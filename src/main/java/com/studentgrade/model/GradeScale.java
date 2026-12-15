package com.studentgrade.model;

/**
 * Defines the grading scale and maps percentage scores to letter grades.
 */
public enum GradeScale {
    A_PLUS("A+", 90.0, "Outstanding"),
    A("A", 80.0, "Excellent"),
    B("B", 70.0, "Very Good"),
    C("C", 60.0, "Good"),
    D("D", 50.0, "Pass"),
    F("F", 0.0, "Fail");

    private final String label;
    private final double minPercentage;
    private final String description;

    GradeScale(String label, double minPercentage, String description) {
        this.label = label;
        this.minPercentage = minPercentage;
        this.description = description;
    }

    public String getLabel() {
        return label;
    }

    public double getMinPercentage() {
        return minPercentage;
    }

    public String getDescription() {
        return description;
    }

    public boolean isPassing() {
        return this != F;
    }

    /**
     * Determines the grade for a given percentage in [0, 100].
     */
    public static GradeScale fromPercentage(double percentage) {
        if (Double.isNaN(percentage) || Double.isInfinite(percentage)) {
            throw new IllegalArgumentException("Percentage must be a finite number.");
        }
        for (GradeScale grade : values()) {
            if (percentage >= grade.minPercentage) {
                return grade;
            }
        }
        return F;
    }
}
