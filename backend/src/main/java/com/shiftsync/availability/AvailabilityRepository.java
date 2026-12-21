package com.shiftsync.availability;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AvailabilityRepository extends JpaRepository<Availability, Long> {
    List<Availability> findByEmployeeIdOrderByDayOfWeekAsc(Long employeeId);

    Optional<Availability> findByEmployeeIdAndDayOfWeek(Long employeeId, int dayOfWeek);
}
