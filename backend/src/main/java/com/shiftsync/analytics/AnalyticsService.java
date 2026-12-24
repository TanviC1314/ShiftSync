package com.shiftsync.analytics;

import com.shiftsync.analytics.dto.AttendanceSummaryResponse;
import com.shiftsync.analytics.dto.LabourCostResponse;
import com.shiftsync.analytics.dto.WorkforceOverviewResponse;
import com.shiftsync.attendance.AttendanceRecord;
import com.shiftsync.attendance.AttendanceRepository;
import com.shiftsync.department.DepartmentRepository;
import com.shiftsync.employee.Employee;
import com.shiftsync.employee.EmployeeRepository;
import com.shiftsync.employee.EmploymentStatus;
import com.shiftsync.leave.LeaveRequestRepository;
import com.shiftsync.leave.LeaveStatus;
import com.shiftsync.location.LocationRepository;
import com.shiftsync.shift.Shift;
import com.shiftsync.shift.ShiftRepository;
import com.shiftsync.shift.ShiftStatus;
import com.shiftsync.swap.ShiftSwapRequestRepository;
import com.shiftsync.swap.SwapStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class AnalyticsService {

    private static final long LATE_THRESHOLD_MINUTES = 5;

    private final EmployeeRepository employeeRepository;
    private final LocationRepository locationRepository;
    private final DepartmentRepository departmentRepository;
    private final ShiftRepository shiftRepository;
    private final LeaveRequestRepository leaveRequestRepository;
    private final ShiftSwapRequestRepository swapRequestRepository;
    private final AttendanceRepository attendanceRepository;

    public AnalyticsService(EmployeeRepository employeeRepository, LocationRepository locationRepository,
                             DepartmentRepository departmentRepository, ShiftRepository shiftRepository,
                             LeaveRequestRepository leaveRequestRepository,
                             ShiftSwapRequestRepository swapRequestRepository,
                             AttendanceRepository attendanceRepository) {
        this.employeeRepository = employeeRepository;
        this.locationRepository = locationRepository;
        this.departmentRepository = departmentRepository;
        this.shiftRepository = shiftRepository;
        this.leaveRequestRepository = leaveRequestRepository;
        this.swapRequestRepository = swapRequestRepository;
        this.attendanceRepository = attendanceRepository;
    }

    public WorkforceOverviewResponse getWorkforceOverview(Long businessId) {
        return new WorkforceOverviewResponse(
                employeeRepository.countByBusinessIdAndEmploymentStatus(businessId, EmploymentStatus.ACTIVE),
                locationRepository.countByBusinessId(businessId),
                departmentRepository.countByBusinessId(businessId),
                shiftRepository.countByBusinessIdAndStatusAndStartsAtAfter(businessId, ShiftStatus.PUBLISHED, Instant.now()),
                leaveRequestRepository.countByBusinessIdAndStatus(businessId, LeaveStatus.PENDING),
                swapRequestRepository.countByBusinessIdAndStatus(businessId, SwapStatus.PENDING)
        );
    }

    public AttendanceSummaryResponse getAttendanceSummary(Long businessId, int windowDays) {
        List<AttendanceRecord> records = recentRecords(businessId, windowDays);

        long completed = records.stream().filter(r -> r.getClockOutAt() != null).count();
        long late = records.stream().filter(this::isLate).count();
        double totalHours = records.stream()
                .filter(r -> r.getClockOutAt() != null)
                .mapToDouble(this::hoursWorked)
                .sum();

        return new AttendanceSummaryResponse(windowDays, records.size(), completed, late, round(totalHours));
    }

    public LabourCostResponse getLabourCost(Long businessId, int windowDays) {
        List<AttendanceRecord> records = recentRecords(businessId, windowDays).stream()
                .filter(r -> r.getClockOutAt() != null)
                .toList();

        Map<String, double[]> hoursAndCostByLocation = new LinkedHashMap<>();
        for (AttendanceRecord record : records) {
            Employee employee = record.getEmployee();
            String locationName = employee.getLocation() != null ? employee.getLocation().getName() : "Unassigned";
            double hours = hoursWorked(record);
            double rate = employee.getHourlyRate() != null ? employee.getHourlyRate().doubleValue() : 0.0;

            double[] totals = hoursAndCostByLocation.computeIfAbsent(locationName, key -> new double[2]);
            totals[0] += hours;
            totals[1] += hours * rate;
        }

        List<LabourCostResponse.LocationCost> byLocation = hoursAndCostByLocation.entrySet().stream()
                .map(entry -> new LabourCostResponse.LocationCost(
                        entry.getKey(),
                        round(entry.getValue()[0]),
                        BigDecimal.valueOf(entry.getValue()[1]).setScale(2, RoundingMode.HALF_UP)))
                .sorted(Comparator.comparing(LabourCostResponse.LocationCost::locationName))
                .toList();

        BigDecimal totalCost = byLocation.stream()
                .map(LabourCostResponse.LocationCost::cost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new LabourCostResponse(windowDays, totalCost, byLocation);
    }

    private List<AttendanceRecord> recentRecords(Long businessId, int windowDays) {
        Instant since = Instant.now().minus(windowDays, ChronoUnit.DAYS);
        return attendanceRepository.findByBusinessIdAndClockInAtAfter(businessId, since);
    }

    private boolean isLate(AttendanceRecord record) {
        Shift shift = record.getShift();
        if (shift == null) {
            return false;
        }
        return Duration.between(shift.getStartsAt(), record.getClockInAt()).toMinutes() > LATE_THRESHOLD_MINUTES;
    }

    private double hoursWorked(AttendanceRecord record) {
        return Duration.between(record.getClockInAt(), record.getClockOutAt()).toMinutes() / 60.0;
    }

    private double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
