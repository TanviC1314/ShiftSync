package com.shiftsync.leave;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {
    List<LeaveRequest> findByBusinessIdOrderByStartsOnDesc(Long businessId);

    List<LeaveRequest> findByEmployeeIdOrderByStartsOnDesc(Long employeeId);

    Optional<LeaveRequest> findByIdAndBusinessId(Long id, Long businessId);

    long countByBusinessIdAndStatus(Long businessId, LeaveStatus status);
}
