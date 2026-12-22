package com.shiftsync.leave.dto;

import com.shiftsync.leave.LeaveStatus;

import java.time.LocalDate;

public record LeaveRequestResponse(
        Long id,
        Long employeeId,
        String employeeName,
        LocalDate startsOn,
        LocalDate endsOn,
        String reason,
        LeaveStatus status
) {
}
