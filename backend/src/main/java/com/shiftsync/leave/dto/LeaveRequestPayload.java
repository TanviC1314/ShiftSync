package com.shiftsync.leave.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record LeaveRequestPayload(
        @NotNull LocalDate startsOn,
        @NotNull LocalDate endsOn,
        @Size(max = 255) String reason
) {
}
