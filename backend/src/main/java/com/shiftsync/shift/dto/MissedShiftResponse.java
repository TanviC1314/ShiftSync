package com.shiftsync.shift.dto;

import java.time.Instant;

public record MissedShiftResponse(
        Long id,
        Long employeeId,
        String employeeName,
        String locationName,
        Instant startsAt,
        Instant endsAt
) {
}
