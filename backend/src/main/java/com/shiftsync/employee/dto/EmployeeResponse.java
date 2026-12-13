package com.shiftsync.employee.dto;

import com.shiftsync.employee.ContractType;
import com.shiftsync.employee.EmploymentStatus;
import com.shiftsync.role.RoleName;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EmployeeResponse(
        Long id,
        String fullName,
        String email,
        String phone,
        RoleName role,
        EmploymentStatus employmentStatus,
        LocalDate hireDate,
        Long locationId,
        String locationName,
        Long departmentId,
        String departmentName,
        BigDecimal hourlyRate,
        ContractType contractType,
        BigDecimal weeklyContractedHours,
        BigDecimal maxWeeklyHours,
        BigDecimal minRestHours
) {
}
