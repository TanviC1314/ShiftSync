package com.shiftsync.attendance;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<AttendanceRecord, Long> {
    List<AttendanceRecord> findByBusinessIdOrderByClockInAtDesc(Long businessId);

    List<AttendanceRecord> findByEmployeeIdOrderByClockInAtDesc(Long employeeId);

    Optional<AttendanceRecord> findFirstByEmployeeIdAndStatusOrderByClockInAtDesc(Long employeeId, AttendanceStatus status);
}
