package com.shiftsync.swap.dto;

import jakarta.validation.constraints.NotNull;

public record ShiftSwapRequestPayload(
        @NotNull Long shiftId,
        Long targetEmployeeId
) {
}
