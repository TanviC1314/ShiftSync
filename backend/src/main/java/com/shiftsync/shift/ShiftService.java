package com.shiftsync.shift;

import com.shiftsync.business.Business;
import com.shiftsync.business.BusinessRepository;
import com.shiftsync.common.exception.ConflictException;
import com.shiftsync.common.exception.ResourceNotFoundException;
import com.shiftsync.department.Department;
import com.shiftsync.department.DepartmentRepository;
import com.shiftsync.employee.Employee;
import com.shiftsync.employee.EmployeeContract;
import com.shiftsync.employee.EmployeeContractRepository;
import com.shiftsync.employee.EmployeeRepository;
import com.shiftsync.location.Location;
import com.shiftsync.location.LocationRepository;
import com.shiftsync.attendance.AttendanceRepository;
import com.shiftsync.availability.AvailabilityRepository;
import com.shiftsync.notification.NotificationService;
import com.shiftsync.notification.NotificationType;
import com.shiftsync.shift.dto.MissedShiftResponse;
import com.shiftsync.shift.dto.ShiftRequest;
import com.shiftsync.shift.dto.ShiftResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@Transactional
public class ShiftService {

    private final ShiftRepository shiftRepository;
    private final BusinessRepository businessRepository;
    private final LocationRepository locationRepository;
    private final DepartmentRepository departmentRepository;
    private final EmployeeRepository employeeRepository;
    private final EmployeeContractRepository contractRepository;
    private final AvailabilityRepository availabilityRepository;
    private final NotificationService notificationService;
    private final AttendanceRepository attendanceRepository;

    public ShiftService(ShiftRepository shiftRepository, BusinessRepository businessRepository,
                         LocationRepository locationRepository, DepartmentRepository departmentRepository,
                         EmployeeRepository employeeRepository, EmployeeContractRepository contractRepository,
                         AvailabilityRepository availabilityRepository, NotificationService notificationService,
                         AttendanceRepository attendanceRepository) {
        this.shiftRepository = shiftRepository;
        this.businessRepository = businessRepository;
        this.locationRepository = locationRepository;
        this.departmentRepository = departmentRepository;
        this.employeeRepository = employeeRepository;
        this.contractRepository = contractRepository;
        this.availabilityRepository = availabilityRepository;
        this.notificationService = notificationService;
        this.attendanceRepository = attendanceRepository;
    }

    public ShiftResponse create(Long businessId, ShiftRequest request) {
        Business business = businessRepository.findById(businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Business not found"));
        Location location = locationRepository.findByIdAndBusinessId(request.locationId(), businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Location not found"));
        Department department = resolveDepartment(businessId, request.departmentId());
        Employee employee = resolveEmployee(businessId, request.employeeId());

        if (employee != null) {
            validateAssignment(employee, request.startsAt(), request.endsAt(), null);
        }

        Shift shift = new Shift(business, location, department, employee, request.startsAt(), request.endsAt(),
                request.notes());
        return toResponse(shiftRepository.save(shift));
    }

    @Transactional(readOnly = true)
    public List<ShiftResponse> listForBusiness(Long businessId) {
        return shiftRepository.findByBusinessIdOrderByStartsAtAsc(businessId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ShiftResponse> listForEmployee(Long businessId, Long employeeId) {
        return shiftRepository.findByEmployeeIdAndBusinessIdOrderByStartsAtAsc(employeeId, businessId).stream()
                .map(this::toResponse)
                .toList();
    }

    public ShiftResponse update(Long businessId, Long shiftId, ShiftRequest request) {
        Shift shift = getOwned(businessId, shiftId);
        Location location = locationRepository.findByIdAndBusinessId(request.locationId(), businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Location not found"));
        Department department = resolveDepartment(businessId, request.departmentId());
        Employee employee = resolveEmployee(businessId, request.employeeId());

        if (employee != null) {
            validateAssignment(employee, request.startsAt(), request.endsAt(), shiftId);
        }

        shift.setLocation(location);
        shift.setDepartment(department);
        shift.setEmployee(employee);
        shift.setStartsAt(request.startsAt());
        shift.setEndsAt(request.endsAt());
        shift.setNotes(request.notes());
        return toResponse(shift);
    }

    public ShiftResponse publish(Long businessId, Long shiftId) {
        Shift shift = getOwned(businessId, shiftId);
        shift.setStatus(ShiftStatus.PUBLISHED);

        if (shift.getEmployee() != null) {
            String when = DateTimeFormatter.ofPattern("EEE d MMM, HH:mm").withZone(ZoneOffset.UTC)
                    .format(shift.getStartsAt());
            notificationService.notify(shift.getBusiness(), shift.getEmployee(), NotificationType.SHIFT_PUBLISHED,
                    "Your shift on " + when + " has been published.");
        }

        return toResponse(shift);
    }

    public void delete(Long businessId, Long shiftId) {
        shiftRepository.delete(getOwned(businessId, shiftId));
    }

    @Transactional(readOnly = true)
    public List<MissedShiftResponse> listMissedForBusiness(Long businessId) {
        return shiftRepository
                .findByBusinessIdAndStatusAndEmployeeIsNotNullAndStartsAtBeforeOrderByStartsAtDesc(
                        businessId, ShiftStatus.PUBLISHED, java.time.Instant.now())
                .stream()
                .filter(shift -> !attendanceRepository.existsByShiftId(shift.getId()))
                .map(shift -> new MissedShiftResponse(
                        shift.getId(),
                        shift.getEmployee().getId(),
                        shift.getEmployee().getFullName(),
                        shift.getLocation().getName(),
                        shift.getStartsAt(),
                        shift.getEndsAt()))
                .toList();
    }

    private void validateAssignment(Employee employee, java.time.Instant startsAt, java.time.Instant endsAt,
                                     Long excludeShiftId) {
        boolean unavailable = availabilityRepository.findByEmployeeIdAndDayOfWeek(employee.getId(), dayOfWeekIndex(startsAt))
                .map(a -> a.isUnavailable())
                .orElse(false);
        if (unavailable) {
            throw new ConflictException(employee.getFullName() + " has marked themselves unavailable on that day");
        }

        List<Shift> overlapping = shiftRepository.findByEmployeeIdAndEndsAtAfterAndStartsAtBefore(
                employee.getId(), startsAt, endsAt);
        for (Shift existing : overlapping) {
            boolean isTheShiftBeingUpdated = excludeShiftId != null && excludeShiftId.equals(existing.getId());
            if (!isTheShiftBeingUpdated) {
                throw new ConflictException(employee.getFullName() + " already has an overlapping shift");
            }
        }

        EmployeeContract contract = contractRepository
                .findFirstByEmployeeIdAndEffectiveToIsNullOrderByEffectiveFromDesc(employee.getId())
                .orElse(null);
        if (contract != null) {
            double minRestHours = contract.getMinRestHours().doubleValue();
            List<Shift> allEmployeeShifts = shiftRepository
                    .findByEmployeeIdAndBusinessIdOrderByStartsAtAsc(employee.getId(), employee.getBusiness().getId());
            for (Shift existing : allEmployeeShifts) {
                if (existing.getId() != null && existing.getId().equals(excludeShiftId)) {
                    continue;
                }
                double gapHoursBefore = Duration.between(existing.getEndsAt(), startsAt).toMinutes() / 60.0;
                double gapHoursAfter = Duration.between(endsAt, existing.getStartsAt()).toMinutes() / 60.0;
                boolean tooCloseAfterExisting = gapHoursBefore >= 0 && gapHoursBefore < minRestHours;
                boolean tooCloseBeforeExisting = gapHoursAfter >= 0 && gapHoursAfter < minRestHours;
                if (tooCloseAfterExisting || tooCloseBeforeExisting) {
                    throw new ConflictException(employee.getFullName() + " would have less than the required "
                            + minRestHours + "h rest between shifts");
                }
            }
        }
    }

    private int dayOfWeekIndex(java.time.Instant instant) {
        DayOfWeek day = instant.atZone(ZoneOffset.UTC).getDayOfWeek();
        return day.getValue() - 1;
    }

    private Department resolveDepartment(Long businessId, Long departmentId) {
        if (departmentId == null) {
            return null;
        }
        return departmentRepository.findByIdAndBusinessId(departmentId, businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
    }

    private Employee resolveEmployee(Long businessId, Long employeeId) {
        if (employeeId == null) {
            return null;
        }
        return employeeRepository.findByIdAndBusinessId(employeeId, businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
    }

    private Shift getOwned(Long businessId, Long shiftId) {
        return shiftRepository.findByIdAndBusinessId(shiftId, businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Shift not found"));
    }

    private ShiftResponse toResponse(Shift shift) {
        Department department = shift.getDepartment();
        Employee employee = shift.getEmployee();
        return new ShiftResponse(
                shift.getId(),
                shift.getLocation().getId(),
                shift.getLocation().getName(),
                department != null ? department.getId() : null,
                department != null ? department.getName() : null,
                employee != null ? employee.getId() : null,
                employee != null ? employee.getFullName() : null,
                shift.getStartsAt(),
                shift.getEndsAt(),
                shift.getStatus(),
                shift.getNotes()
        );
    }
}
