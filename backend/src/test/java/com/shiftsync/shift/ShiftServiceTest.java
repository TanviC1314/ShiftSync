package com.shiftsync.shift;

import com.shiftsync.attendance.AttendanceRepository;
import com.shiftsync.availability.Availability;
import com.shiftsync.availability.AvailabilityRepository;
import com.shiftsync.business.Business;
import com.shiftsync.business.BusinessRepository;
import com.shiftsync.department.DepartmentRepository;
import com.shiftsync.employee.Employee;
import com.shiftsync.employee.EmployeeContractRepository;
import com.shiftsync.employee.EmployeeRepository;
import com.shiftsync.location.Location;
import com.shiftsync.location.LocationRepository;
import com.shiftsync.notification.NotificationService;
import com.shiftsync.shift.dto.ShiftRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ShiftServiceTest {

    @Mock
    private ShiftRepository shiftRepository;
    @Mock
    private BusinessRepository businessRepository;
    @Mock
    private LocationRepository locationRepository;
    @Mock
    private DepartmentRepository departmentRepository;
    @Mock
    private EmployeeRepository employeeRepository;
    @Mock
    private EmployeeContractRepository contractRepository;
    @Mock
    private AvailabilityRepository availabilityRepository;
    @Mock
    private NotificationService notificationService;
    @Mock
    private AttendanceRepository attendanceRepository;

    @Test
    void create_rejectsOverlappingShiftForSameEmployee() throws Exception {
        ShiftService service = new ShiftService(shiftRepository, businessRepository, locationRepository,
                departmentRepository, employeeRepository, contractRepository, availabilityRepository,
                notificationService, attendanceRepository);

        Business business = new Business("Corner Cafe", "corner-cafe-abc", "UTC");
        setId(business, Business.class, 1L);
        Location location = new Location(business, "Main", null, "UTC");
        setId(location, Location.class, 1L);
        Employee employee = new Employee(null, business, null, null, "Alex Staff", null);
        setId(employee, Employee.class, 1L);

        Instant start = Instant.now().plus(1, ChronoUnit.DAYS);
        Instant end = start.plus(4, ChronoUnit.HOURS);

        lenient().when(businessRepository.findById(1L)).thenReturn(Optional.of(business));
        lenient().when(locationRepository.findByIdAndBusinessId(1L, 1L)).thenReturn(Optional.of(location));
        when(employeeRepository.findByIdAndBusinessId(1L, 1L)).thenReturn(Optional.of(employee));
        when(availabilityRepository.findByEmployeeIdAndDayOfWeek(any(), anyInt())).thenReturn(Optional.empty());
        Shift existingShift = new Shift(business, location, null, employee, start, end, null);
        when(shiftRepository.findByEmployeeIdAndEndsAtAfterAndStartsAtBefore(1L, start, end))
                .thenReturn(List.of(existingShift));

        ShiftRequest request = new ShiftRequest(1L, null, 1L, start, end, null);

        assertThatThrownBy(() -> service.create(1L, request))
                .isInstanceOf(com.shiftsync.common.exception.ConflictException.class)
                .hasMessageContaining("overlapping");
    }

    @Test
    void create_rejectsWhenEmployeeIsUnavailableThatDay() throws Exception {
        ShiftService service = new ShiftService(shiftRepository, businessRepository, locationRepository,
                departmentRepository, employeeRepository, contractRepository, availabilityRepository,
                notificationService, attendanceRepository);

        Business business = new Business("Corner Cafe", "corner-cafe-abc", "UTC");
        setId(business, Business.class, 1L);
        Location location = new Location(business, "Main", null, "UTC");
        setId(location, Location.class, 1L);
        Employee employee = new Employee(null, business, null, null, "Alex Staff", null);
        setId(employee, Employee.class, 1L);

        Instant start = Instant.now().plus(1, ChronoUnit.DAYS);
        Instant end = start.plus(4, ChronoUnit.HOURS);

        lenient().when(businessRepository.findById(1L)).thenReturn(Optional.of(business));
        lenient().when(locationRepository.findByIdAndBusinessId(1L, 1L)).thenReturn(Optional.of(location));
        when(employeeRepository.findByIdAndBusinessId(1L, 1L)).thenReturn(Optional.of(employee));
        Availability unavailable = new Availability(employee, 0, null, null, true);
        when(availabilityRepository.findByEmployeeIdAndDayOfWeek(any(), anyInt())).thenReturn(Optional.of(unavailable));

        ShiftRequest request = new ShiftRequest(1L, null, 1L, start, end, null);

        assertThatThrownBy(() -> service.create(1L, request))
                .isInstanceOf(com.shiftsync.common.exception.ConflictException.class)
                .hasMessageContaining("unavailable");
    }

    private void setId(Object target, Class<?> type, Long id) throws Exception {
        Field field = type.getDeclaredField("id");
        field.setAccessible(true);
        field.set(target, id);
    }
}
