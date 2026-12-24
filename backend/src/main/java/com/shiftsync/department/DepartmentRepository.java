package com.shiftsync.department;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DepartmentRepository extends JpaRepository<Department, Long> {
    List<Department> findByBusinessIdOrderByNameAsc(Long businessId);

    Optional<Department> findByIdAndBusinessId(Long id, Long businessId);

    long countByBusinessId(Long businessId);
}
