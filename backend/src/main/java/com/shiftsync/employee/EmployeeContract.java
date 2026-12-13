package com.shiftsync.employee;

import com.shiftsync.common.entity.AuditedEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "employee_contracts")
public class EmployeeContract extends AuditedEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Enumerated(EnumType.STRING)
    @Column(name = "contract_type", nullable = false, length = 20)
    private ContractType contractType = ContractType.FULL_TIME;

    @Column(name = "weekly_contracted_hours", nullable = false, precision = 5, scale = 2)
    private BigDecimal weeklyContractedHours;

    @Column(name = "max_weekly_hours", nullable = false, precision = 5, scale = 2)
    private BigDecimal maxWeeklyHours = BigDecimal.valueOf(40);

    @Column(name = "min_rest_hours", nullable = false, precision = 4, scale = 2)
    private BigDecimal minRestHours = BigDecimal.valueOf(11);

    @Column(name = "effective_from", nullable = false)
    private LocalDate effectiveFrom = LocalDate.now();

    @Column(name = "effective_to")
    private LocalDate effectiveTo;

    protected EmployeeContract() {
    }

    public EmployeeContract(Employee employee, ContractType contractType, BigDecimal weeklyContractedHours,
                             BigDecimal maxWeeklyHours, BigDecimal minRestHours) {
        this.employee = employee;
        this.contractType = contractType;
        this.weeklyContractedHours = weeklyContractedHours;
        this.maxWeeklyHours = maxWeeklyHours;
        this.minRestHours = minRestHours;
    }

    public Long getId() {
        return id;
    }

    public Employee getEmployee() {
        return employee;
    }

    public ContractType getContractType() {
        return contractType;
    }

    public void setContractType(ContractType contractType) {
        this.contractType = contractType;
    }

    public BigDecimal getWeeklyContractedHours() {
        return weeklyContractedHours;
    }

    public void setWeeklyContractedHours(BigDecimal weeklyContractedHours) {
        this.weeklyContractedHours = weeklyContractedHours;
    }

    public BigDecimal getMaxWeeklyHours() {
        return maxWeeklyHours;
    }

    public void setMaxWeeklyHours(BigDecimal maxWeeklyHours) {
        this.maxWeeklyHours = maxWeeklyHours;
    }

    public BigDecimal getMinRestHours() {
        return minRestHours;
    }

    public void setMinRestHours(BigDecimal minRestHours) {
        this.minRestHours = minRestHours;
    }

    public LocalDate getEffectiveFrom() {
        return effectiveFrom;
    }

    public LocalDate getEffectiveTo() {
        return effectiveTo;
    }

    public void setEffectiveTo(LocalDate effectiveTo) {
        this.effectiveTo = effectiveTo;
    }
}
