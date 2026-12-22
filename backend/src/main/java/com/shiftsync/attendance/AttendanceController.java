package com.shiftsync.attendance;

import com.shiftsync.attendance.dto.AttendanceResponse;
import com.shiftsync.attendance.dto.ClockInRequest;
import com.shiftsync.common.exception.ResourceNotFoundException;
import com.shiftsync.employee.EmployeeRepository;
import com.shiftsync.security.CurrentUserProvider;
import com.shiftsync.security.CurrentUserPrincipal;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;
    private final EmployeeRepository employeeRepository;
    private final CurrentUserProvider currentUserProvider;

    public AttendanceController(AttendanceService attendanceService, EmployeeRepository employeeRepository,
                                 CurrentUserProvider currentUserProvider) {
        this.attendanceService = attendanceService;
        this.employeeRepository = employeeRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @PostMapping("/clock-in")
    public AttendanceResponse clockIn(@Valid @RequestBody(required = false) ClockInRequest request) {
        CurrentUserPrincipal principal = currentUserProvider.get();
        Long employeeId = ownEmployeeId(principal);
        Long shiftId = request != null ? request.shiftId() : null;
        return attendanceService.clockIn(principal.businessId(), employeeId, shiftId);
    }

    @PostMapping("/clock-out")
    public AttendanceResponse clockOut() {
        CurrentUserPrincipal principal = currentUserProvider.get();
        return attendanceService.clockOut(principal.businessId(), ownEmployeeId(principal));
    }

    @GetMapping("/me")
    public List<AttendanceResponse> mine() {
        CurrentUserPrincipal principal = currentUserProvider.get();
        return attendanceService.listForEmployee(ownEmployeeId(principal));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public List<AttendanceResponse> all() {
        return attendanceService.listForBusiness(currentUserProvider.get().businessId());
    }

    private Long ownEmployeeId(CurrentUserPrincipal principal) {
        return employeeRepository.findByUserId(principal.userId())
                .filter(e -> e.getBusiness().getId().equals(principal.businessId()))
                .orElseThrow(() -> new ResourceNotFoundException("Employee profile not found"))
                .getId();
    }
}
