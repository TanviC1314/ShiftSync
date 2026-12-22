package com.shiftsync.attendance;

import com.shiftsync.attendance.dto.AttendanceResponse;
import com.shiftsync.business.Business;
import com.shiftsync.business.BusinessRepository;
import com.shiftsync.common.exception.ConflictException;
import com.shiftsync.common.exception.ResourceNotFoundException;
import com.shiftsync.employee.Employee;
import com.shiftsync.employee.EmployeeRepository;
import com.shiftsync.shift.Shift;
import com.shiftsync.shift.ShiftRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
@Transactional
public class AttendanceService {

    private static final long LATE_THRESHOLD_MINUTES = 5;

    private final AttendanceRepository attendanceRepository;
    private final BusinessRepository businessRepository;
    private final EmployeeRepository employeeRepository;
    private final ShiftRepository shiftRepository;

    public AttendanceService(AttendanceRepository attendanceRepository, BusinessRepository businessRepository,
                              EmployeeRepository employeeRepository, ShiftRepository shiftRepository) {
        this.attendanceRepository = attendanceRepository;
        this.businessRepository = businessRepository;
        this.employeeRepository = employeeRepository;
        this.shiftRepository = shiftRepository;
    }

    public AttendanceResponse clockIn(Long businessId, Long employeeId, Long shiftId) {
        attendanceRepository.findFirstByEmployeeIdAndStatusOrderByClockInAtDesc(employeeId, AttendanceStatus.ACTIVE)
                .ifPresent(active -> {
                    throw new ConflictException("You are already clocked in since " + active.getClockInAt());
                });

        Business business = businessRepository.findById(businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Business not found"));
        Employee employee = employeeRepository.findByIdAndBusinessId(employeeId, businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
        Shift shift = null;
        if (shiftId != null) {
            shift = shiftRepository.findByIdAndBusinessId(shiftId, businessId)
                    .orElseThrow(() -> new ResourceNotFoundException("Shift not found"));
        }

        AttendanceRecord record = new AttendanceRecord(business, employee, shift, Instant.now());
        return toResponse(attendanceRepository.save(record));
    }

    public AttendanceResponse clockOut(Long businessId, Long employeeId) {
        AttendanceRecord record = attendanceRepository
                .findFirstByEmployeeIdAndStatusOrderByClockInAtDesc(employeeId, AttendanceStatus.ACTIVE)
                .filter(r -> r.getBusiness().getId().equals(businessId))
                .orElseThrow(() -> new ConflictException("You are not currently clocked in"));
        record.setClockOutAt(Instant.now());
        record.setStatus(AttendanceStatus.COMPLETED);
        return toResponse(record);
    }

    @Transactional(readOnly = true)
    public List<AttendanceResponse> listForEmployee(Long employeeId) {
        return attendanceRepository.findByEmployeeIdOrderByClockInAtDesc(employeeId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AttendanceResponse> listForBusiness(Long businessId) {
        return attendanceRepository.findByBusinessIdOrderByClockInAtDesc(businessId).stream()
                .map(this::toResponse)
                .toList();
    }

    private AttendanceResponse toResponse(AttendanceRecord record) {
        Shift shift = record.getShift();
        boolean late = false;
        Instant scheduledStart = null;
        if (shift != null) {
            scheduledStart = shift.getStartsAt();
            late = Duration.between(scheduledStart, record.getClockInAt()).toMinutes() > LATE_THRESHOLD_MINUTES;
        }
        return new AttendanceResponse(
                record.getId(),
                record.getEmployee().getId(),
                record.getEmployee().getFullName(),
                shift != null ? shift.getId() : null,
                scheduledStart,
                record.getClockInAt(),
                record.getClockOutAt(),
                record.getStatus(),
                late
        );
    }
}
