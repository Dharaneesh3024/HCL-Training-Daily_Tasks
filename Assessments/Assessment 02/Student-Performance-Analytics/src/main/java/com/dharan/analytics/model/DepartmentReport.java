package com.dharan.analytics.model;

public record DepartmentReport(
        String department,
        long studentCount,
        double averageMarks,
        double averagePercentage,
        String topperName,
        double highestTotal
) {
}
