package com.shiftsync.swap;

import com.shiftsync.common.exception.ResourceNotFoundException;
import com.shiftsync.employee.EmployeeRepository;
import com.shiftsync.security.CurrentUserPrincipal;
import com.shiftsync.security.CurrentUserProvider;
import com.shiftsync.swap.dto.ShiftSwapRequestPayload;
import com.shiftsync.swap.dto.ShiftSwapRequestResponse;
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
@RequestMapping("/api/shift-swaps")
public class ShiftSwapRequestController {

    private final ShiftSwapRequestService swapService;
    private final EmployeeRepository employeeRepository;
    private final CurrentUserProvider currentUserProvider;

    public ShiftSwapRequestController(ShiftSwapRequestService swapService, EmployeeRepository employeeRepository,
                                       CurrentUserProvider currentUserProvider) {
        this.swapService = swapService;
        this.employeeRepository = employeeRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @PostMapping("/me")
    @ResponseStatus(HttpStatus.CREATED)
    public ShiftSwapRequestResponse create(@Valid @RequestBody ShiftSwapRequestPayload payload) {
        CurrentUserPrincipal principal = currentUserProvider.get();
        return swapService.create(principal.businessId(), ownEmployeeId(principal), payload);
    }

    @GetMapping("/me")
    public List<ShiftSwapRequestResponse> mine() {
        return swapService.listForEmployee(ownEmployeeId(currentUserProvider.get()));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public List<ShiftSwapRequestResponse> all() {
        return swapService.listForBusiness(currentUserProvider.get().businessId());
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ShiftSwapRequestResponse approve(@PathVariable Long id) {
        CurrentUserPrincipal principal = currentUserProvider.get();
        return swapService.approve(principal.businessId(), id, principal.userId());
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ShiftSwapRequestResponse reject(@PathVariable Long id) {
        CurrentUserPrincipal principal = currentUserProvider.get();
        return swapService.reject(principal.businessId(), id, principal.userId());
    }

    private Long ownEmployeeId(CurrentUserPrincipal principal) {
        return employeeRepository.findByUserId(principal.userId())
                .filter(e -> e.getBusiness().getId().equals(principal.businessId()))
                .orElseThrow(() -> new ResourceNotFoundException("Employee profile not found"))
                .getId();
    }
}
