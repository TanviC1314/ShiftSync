package com.shiftsync.availability.dto;

import java.time.LocalTime;

public record AvailabilityResponse(
        int dayOfWeek,
        LocalTime startTime,
        LocalTime endTime,
        boolean unavailable
) {
}
