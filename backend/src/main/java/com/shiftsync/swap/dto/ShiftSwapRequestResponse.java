package com.shiftsync.swap.dto;

import com.shiftsync.swap.SwapStatus;

public record ShiftSwapRequestResponse(
        Long id,
        Long shiftId,
        Long requestingEmployeeId,
        String requestingEmployeeName,
        Long targetEmployeeId,
        String targetEmployeeName,
        SwapStatus status
) {
}
