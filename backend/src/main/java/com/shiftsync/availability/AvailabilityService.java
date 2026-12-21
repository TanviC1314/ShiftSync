package com.shiftsync.availability;

import com.shiftsync.availability.dto.AvailabilityDayRequest;
import com.shiftsync.availability.dto.AvailabilityResponse;
import com.shiftsync.common.exception.ResourceNotFoundException;
import com.shiftsync.employee.Employee;
import com.shiftsync.employee.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class AvailabilityService {

    private final AvailabilityRepository availabilityRepository;
    private final EmployeeRepository employeeRepository;

    public AvailabilityService(AvailabilityRepository availabilityRepository, EmployeeRepository employeeRepository) {
        this.availabilityRepository = availabilityRepository;
        this.employeeRepository = employeeRepository;
    }

    @Transactional(readOnly = true)
    public List<AvailabilityResponse> listForEmployee(Long businessId, Long employeeId) {
        Employee employee = ownedEmployee(businessId, employeeId);
        return availabilityRepository.findByEmployeeIdOrderByDayOfWeekAsc(employee.getId()).stream()
                .map(this::toResponse)
                .toList();
    }

    public List<AvailabilityResponse> replaceForEmployee(Long businessId, Long employeeId,
                                                           List<AvailabilityDayRequest> days) {
        Employee employee = ownedEmployee(businessId, employeeId);
        return days.stream()
                .map(day -> {
                    Availability availability = availabilityRepository
                            .findByEmployeeIdAndDayOfWeek(employee.getId(), day.dayOfWeek())
                            .orElseGet(() -> new Availability(employee, day.dayOfWeek(), day.startTime(), day.endTime(), day.unavailable()));
                    availability.setStartTime(day.startTime());
                    availability.setEndTime(day.endTime());
                    availability.setUnavailable(day.unavailable());
                    return toResponse(availabilityRepository.save(availability));
                })
                .toList();
    }

    private Employee ownedEmployee(Long businessId, Long employeeId) {
        return employeeRepository.findByIdAndBusinessId(employeeId, businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
    }

    private AvailabilityResponse toResponse(Availability availability) {
        return new AvailabilityResponse(availability.getDayOfWeek(), availability.getStartTime(),
                availability.getEndTime(), availability.isUnavailable());
    }
}
