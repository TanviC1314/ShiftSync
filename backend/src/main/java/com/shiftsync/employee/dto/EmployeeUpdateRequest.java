package com.shiftsync.employee.dto;

import com.shiftsync.employee.EmploymentStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record EmployeeUpdateRequest(
        @NotBlank @Size(max = 150) String fullName,
        @Size(max = 32) String phone,
        Long locationId,
        Long departmentId,
        @NotNull EmploymentStatus employmentStatus,
        BigDecimal hourlyRate
) {
}
