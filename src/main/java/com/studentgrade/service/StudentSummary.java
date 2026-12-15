package com.studentgrade.service;

/**
 * Aggregated academic statistics across displayed student records.
 */
public record StudentSummary(
        int totalStudents,
        double averagePercentage,
        double highestPercentage,
        String topStudentName,
        double passRate
) {
}
