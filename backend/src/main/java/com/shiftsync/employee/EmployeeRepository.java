package com.shiftsync.employee;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    List<Employee> findByBusinessIdOrderByFullNameAsc(Long businessId);

    Optional<Employee> findByIdAndBusinessId(Long id, Long businessId);

    Optional<Employee> findByUserId(Long userId);

    long countByBusinessIdAndEmploymentStatus(Long businessId, EmploymentStatus employmentStatus);
}
