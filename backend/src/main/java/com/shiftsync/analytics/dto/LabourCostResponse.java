package com.shiftsync.analytics.dto;

import java.math.BigDecimal;
import java.util.List;

public record LabourCostResponse(
        int windowDays,
        BigDecimal totalCost,
        List<LocationCost> byLocation
) {
    public record LocationCost(String locationName, double hours, BigDecimal cost) {
    }
}
