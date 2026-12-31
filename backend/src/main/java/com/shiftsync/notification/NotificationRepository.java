package com.shiftsync.notification;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByEmployeeIdOrderByCreatedAtDesc(Long employeeId);

    long countByEmployeeIdAndReadFalse(Long employeeId);

    Optional<Notification> findByIdAndEmployeeId(Long id, Long employeeId);
}
