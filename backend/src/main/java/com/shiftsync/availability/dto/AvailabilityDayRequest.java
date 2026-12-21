package com.shiftsync.availability.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import java.time.LocalTime;

public record AvailabilityDayRequest(
        @Min(0) @Max(6) int dayOfWeek,
        LocalTime startTime,
        LocalTime endTime,
        boolean unavailable
) {
}
