package com.shiftsync.attendance.dto;

import com.shiftsync.attendance.AttendanceStatus;

import java.time.Instant;

public record AttendanceResponse(
        Long id,
        Long employeeId,
        String employeeName,
        Long shiftId,
        Instant scheduledStartsAt,
        Instant clockInAt,
        Instant clockOutAt,
        AttendanceStatus status,
        boolean late
) {
}
