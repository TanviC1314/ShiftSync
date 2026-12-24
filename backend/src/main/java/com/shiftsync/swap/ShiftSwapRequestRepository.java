package com.shiftsync.swap;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ShiftSwapRequestRepository extends JpaRepository<ShiftSwapRequest, Long> {
    List<ShiftSwapRequest> findByBusinessIdOrderByCreatedAtDesc(Long businessId);

    List<ShiftSwapRequest> findByRequestingEmployeeIdOrderByCreatedAtDesc(Long employeeId);

    Optional<ShiftSwapRequest> findByIdAndBusinessId(Long id, Long businessId);

    long countByBusinessIdAndStatus(Long businessId, SwapStatus status);
}
