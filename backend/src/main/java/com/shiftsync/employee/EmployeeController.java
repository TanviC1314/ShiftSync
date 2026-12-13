package com.shiftsync.employee;

import com.shiftsync.employee.dto.EmployeeContractRequest;
import com.shiftsync.employee.dto.EmployeeCreateRequest;
import com.shiftsync.employee.dto.EmployeeResponse;
import com.shiftsync.employee.dto.EmployeeUpdateRequest;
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
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;
    private final CurrentUserProvider currentUserProvider;

    public EmployeeController(EmployeeService employeeService, CurrentUserProvider currentUserProvider) {
        this.employeeService = employeeService;
        this.currentUserProvider = currentUserProvider;
    }

    @GetMapping("/me")
    public EmployeeResponse me() {
        var principal = currentUserProvider.get();
        return employeeService.getOwnProfile(principal.businessId(), principal.userId());
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public List<EmployeeResponse> list() {
        return employeeService.listForBusiness(currentUserProvider.get().businessId());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public EmployeeResponse getOne(@PathVariable Long id) {
        return employeeService.getOne(currentUserProvider.get().businessId(), id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public EmployeeResponse create(@Valid @RequestBody EmployeeCreateRequest request) {
        return employeeService.create(currentUserProvider.get().businessId(), request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public EmployeeResponse update(@PathVariable Long id, @Valid @RequestBody EmployeeUpdateRequest request) {
        return employeeService.update(currentUserProvider.get().businessId(), id, request);
    }

    @PutMapping("/{id}/contract")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public EmployeeResponse updateContract(@PathVariable Long id, @Valid @RequestBody EmployeeContractRequest request) {
        return employeeService.updateContract(currentUserProvider.get().businessId(), id, request);
    }
}
