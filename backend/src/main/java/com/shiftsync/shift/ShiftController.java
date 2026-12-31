package com.shiftsync.shift;

import com.shiftsync.common.exception.ResourceNotFoundException;
import com.shiftsync.employee.EmployeeRepository;
import com.shiftsync.security.CurrentUserProvider;
import com.shiftsync.shift.dto.MissedShiftResponse;
import com.shiftsync.shift.dto.ShiftRequest;
import com.shiftsync.shift.dto.ShiftResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@RequestMapping("/api/shifts")
public class ShiftController {

    private final ShiftService shiftService;
    private final EmployeeRepository employeeRepository;
    private final CurrentUserProvider currentUserProvider;

    public ShiftController(ShiftService shiftService, EmployeeRepository employeeRepository,
                            CurrentUserProvider currentUserProvider) {
        this.shiftService = shiftService;
        this.employeeRepository = employeeRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public List<ShiftResponse> list() {
        return shiftService.listForBusiness(currentUserProvider.get().businessId());
    }

    @GetMapping("/missed")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public List<MissedShiftResponse> missed() {
        return shiftService.listMissedForBusiness(currentUserProvider.get().businessId());
    }

    @GetMapping("/me")
    public List<ShiftResponse> mine() {
        var principal = currentUserProvider.get();
        Long employeeId = employeeRepository.findByUserId(principal.userId())
                .filter(e -> e.getBusiness().getId().equals(principal.businessId()))
                .orElseThrow(() -> new ResourceNotFoundException("Employee profile not found"))
                .getId();
        return shiftService.listForEmployee(principal.businessId(), employeeId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ShiftResponse create(@Valid @RequestBody ShiftRequest request) {
        return shiftService.create(currentUserProvider.get().businessId(), request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ShiftResponse update(@PathVariable Long id, @Valid @RequestBody ShiftRequest request) {
        return shiftService.update(currentUserProvider.get().businessId(), id, request);
    }

    @PutMapping("/{id}/publish")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public ShiftResponse publish(@PathVariable Long id) {
        return shiftService.publish(currentUserProvider.get().businessId(), id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public void delete(@PathVariable Long id) {
        shiftService.delete(currentUserProvider.get().businessId(), id);
    }
}
