package com.shiftsync.employee.dto;

import com.shiftsync.employee.ContractType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record EmployeeContractRequest(
        @NotNull ContractType contractType,
        @NotNull @Positive BigDecimal weeklyContractedHours,
        @NotNull @Positive BigDecimal maxWeeklyHours,
        @NotNull @Positive BigDecimal minRestHours
) {
}
