package com.shiftsync.shift;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface ShiftRepository extends JpaRepository<Shift, Long> {
    List<Shift> findByBusinessIdOrderByStartsAtAsc(Long businessId);

    List<Shift> findByEmployeeIdAndBusinessIdOrderByStartsAtAsc(Long employeeId, Long businessId);

    Optional<Shift> findByIdAndBusinessId(Long id, Long businessId);

    List<Shift> findByEmployeeIdAndEndsAtAfterAndStartsAtBefore(Long employeeId, Instant startsAt, Instant endsAt);

    long countByBusinessIdAndStatusAndStartsAtAfter(Long businessId, ShiftStatus status, Instant startsAt);

    List<Shift> findByBusinessIdAndStatusAndEmployeeIsNotNullAndStartsAtBeforeOrderByStartsAtDesc(
            Long businessId, ShiftStatus status, Instant startsAt);
}
