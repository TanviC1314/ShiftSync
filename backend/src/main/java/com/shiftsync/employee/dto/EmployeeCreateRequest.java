package com.shiftsync.employee.dto;

import com.shiftsync.employee.ContractType;
import com.shiftsync.role.RoleName;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record EmployeeCreateRequest(
        @NotBlank @Size(max = 150) String fullName,
        @NotBlank @Email @Size(max = 190) String email,
        @Size(max = 32) String phone,
        @NotBlank String temporaryPassword,
        @NotNull RoleName role,
        Long locationId,
        Long departmentId,
        @NotNull ContractType contractType,
        @NotNull @Positive BigDecimal weeklyContractedHours,
        BigDecimal maxWeeklyHours,
        BigDecimal minRestHours,
        BigDecimal hourlyRate
) {
}
