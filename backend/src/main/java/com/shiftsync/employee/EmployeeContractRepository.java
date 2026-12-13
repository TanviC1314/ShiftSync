package com.shiftsync.employee;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmployeeContractRepository extends JpaRepository<EmployeeContract, Long> {
    Optional<EmployeeContract> findFirstByEmployeeIdAndEffectiveToIsNullOrderByEffectiveFromDesc(Long employeeId);
}
