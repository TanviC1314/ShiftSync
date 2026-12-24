package com.shiftsync.analytics.dto;

public record WorkforceOverviewResponse(
        long activeEmployees,
        long locations,
        long departments,
        long upcomingPublishedShifts,
        long pendingLeaveRequests,
        long pendingSwapRequests
) {
}
