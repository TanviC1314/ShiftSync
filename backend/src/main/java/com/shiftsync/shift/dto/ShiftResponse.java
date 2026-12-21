package com.shiftsync.shift.dto;

import com.shiftsync.shift.ShiftStatus;

import java.time.Instant;

public record ShiftResponse(
        Long id,
        Long locationId,
        String locationName,
        Long departmentId,
        String departmentName,
        Long employeeId,
        String employeeName,
        Instant startsAt,
        Instant endsAt,
        ShiftStatus status,
        String notes
) {
}
