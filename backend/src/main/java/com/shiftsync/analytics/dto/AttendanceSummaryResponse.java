package com.shiftsync.analytics.dto;

public record AttendanceSummaryResponse(
        int windowDays,
        long totalSessions,
        long completedSessions,
        long lateSessions,
        double totalHoursWorked
) {
}
