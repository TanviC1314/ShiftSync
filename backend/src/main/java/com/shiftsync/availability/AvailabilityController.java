package com.shiftsync.availability;

import com.shiftsync.availability.dto.AvailabilityDayRequest;
import com.shiftsync.availability.dto.AvailabilityResponse;
import com.shiftsync.employee.EmployeeRepository;
import com.shiftsync.common.exception.ResourceNotFoundException;
import com.shiftsync.security.CurrentUserProvider;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/availability")
public class AvailabilityController {

    private final AvailabilityService availabilityService;
    private final EmployeeRepository employeeRepository;
    private final CurrentUserProvider currentUserProvider;

    public AvailabilityController(AvailabilityService availabilityService, EmployeeRepository employeeRepository,
                                   CurrentUserProvider currentUserProvider) {
        this.availabilityService = availabilityService;
        this.employeeRepository = employeeRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @GetMapping("/me")
    public List<AvailabilityResponse> me() {
        var principal = currentUserProvider.get();
        Long employeeId = ownEmployeeId(principal.businessId(), principal.userId());
        return availabilityService.listForEmployee(principal.businessId(), employeeId);
    }

    @PutMapping("/me")
    public List<AvailabilityResponse> updateMine(@Valid @RequestBody List<AvailabilityDayRequest> days) {
        var principal = currentUserProvider.get();
        Long employeeId = ownEmployeeId(principal.businessId(), principal.userId());
        return availabilityService.replaceForEmployee(principal.businessId(), employeeId, days);
    }

    @GetMapping("/employees/{employeeId}")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public List<AvailabilityResponse> forEmployee(@PathVariable Long employeeId) {
        return availabilityService.listForEmployee(currentUserProvider.get().businessId(), employeeId);
    }

    private Long ownEmployeeId(Long businessId, Long userId) {
        return employeeRepository.findByUserId(userId)
                .filter(e -> e.getBusiness().getId().equals(businessId))
                .orElseThrow(() -> new ResourceNotFoundException("Employee profile not found"))
                .getId();
    }
}
