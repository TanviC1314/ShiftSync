package com.shiftsync.leave;

import com.shiftsync.common.exception.ResourceNotFoundException;
import com.shiftsync.employee.EmployeeRepository;
import com.shiftsync.leave.dto.LeaveRequestPayload;
import com.shiftsync.leave.dto.LeaveRequestResponse;
import com.shiftsync.security.CurrentUserPrincipal;
import com.shiftsync.security.CurrentUserProvider;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/leave-requests")
public class LeaveRequestController {

    private final LeaveRequestService leaveRequestService;
    private final EmployeeRepository employeeRepository;
    private final CurrentUserProvider currentUserProvider;

    public LeaveRequestController(LeaveRequestService leaveRequestService, EmployeeRepository employeeRepository,
                                   CurrentUserProvider currentUserProvider) {
        this.leaveRequestService = leaveRequestService;
        this.employeeRepository = employeeRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @PostMapping("/me")
    @ResponseStatus(HttpStatus.CREATED)
    public LeaveRequestResponse create(@Valid @RequestBody LeaveRequestPayload payload) {
        CurrentUserPrincipal principal = currentUserProvider.get();
        return leaveRequestService.create(principal.businessId(), ownEmployeeId(principal), payload);
    }

    @GetMapping("/me")
    public List<LeaveRequestResponse> mine() {
        return leaveRequestService.listForEmployee(ownEmployeeId(currentUserProvider.get()));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public List<LeaveRequestResponse> all() {
        return leaveRequestService.listForBusiness(currentUserProvider.get().businessId());
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public LeaveRequestResponse approve(@PathVariable Long id) {
        CurrentUserPrincipal principal = currentUserProvider.get();
        return leaveRequestService.decide(principal.businessId(), id, principal.userId(), LeaveStatus.APPROVED);
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public LeaveRequestResponse reject(@PathVariable Long id) {
        CurrentUserPrincipal principal = currentUserProvider.get();
        return leaveRequestService.decide(principal.businessId(), id, principal.userId(), LeaveStatus.REJECTED);
    }

    private Long ownEmployeeId(CurrentUserPrincipal principal) {
        return employeeRepository.findByUserId(principal.userId())
                .filter(e -> e.getBusiness().getId().equals(principal.businessId()))
                .orElseThrow(() -> new ResourceNotFoundException("Employee profile not found"))
                .getId();
    }
}
