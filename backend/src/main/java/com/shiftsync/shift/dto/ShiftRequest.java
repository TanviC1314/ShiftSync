package com.shiftsync.shift.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record ShiftRequest(
        @NotNull Long locationId,
        Long departmentId,
        Long employeeId,
        @NotNull Instant startsAt,
        @NotNull @Future Instant endsAt,
        @Size(max = 255) String notes
) {
}
