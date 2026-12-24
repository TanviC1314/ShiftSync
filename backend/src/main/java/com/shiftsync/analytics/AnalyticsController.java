package com.shiftsync.analytics;

import com.shiftsync.analytics.dto.AttendanceSummaryResponse;
import com.shiftsync.analytics.dto.LabourCostResponse;
import com.shiftsync.analytics.dto.WorkforceOverviewResponse;
import com.shiftsync.security.CurrentUserProvider;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analytics")
@PreAuthorize("hasAnyRole('OWNER','MANAGER')")
public class AnalyticsController {

    private final AnalyticsService analyticsService;
    private final CurrentUserProvider currentUserProvider;

    public AnalyticsController(AnalyticsService analyticsService, CurrentUserProvider currentUserProvider) {
        this.analyticsService = analyticsService;
        this.currentUserProvider = currentUserProvider;
    }

    @GetMapping("/overview")
    public WorkforceOverviewResponse overview() {
        return analyticsService.getWorkforceOverview(currentUserProvider.get().businessId());
    }

    @GetMapping("/attendance")
    public AttendanceSummaryResponse attendanceSummary(@RequestParam(defaultValue = "30") int windowDays) {
        return analyticsService.getAttendanceSummary(currentUserProvider.get().businessId(), windowDays);
    }

    @GetMapping("/labour-cost")
    public LabourCostResponse labourCost(@RequestParam(defaultValue = "30") int windowDays) {
        return analyticsService.getLabourCost(currentUserProvider.get().businessId(), windowDays);
    }
}
