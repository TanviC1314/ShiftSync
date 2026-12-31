package com.shiftsync.notification;

import com.shiftsync.common.exception.ResourceNotFoundException;
import com.shiftsync.employee.EmployeeRepository;
import com.shiftsync.notification.dto.NotificationResponse;
import com.shiftsync.security.CurrentUserPrincipal;
import com.shiftsync.security.CurrentUserProvider;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final EmployeeRepository employeeRepository;
    private final CurrentUserProvider currentUserProvider;

    public NotificationController(NotificationService notificationService, EmployeeRepository employeeRepository,
                                   CurrentUserProvider currentUserProvider) {
        this.notificationService = notificationService;
        this.employeeRepository = employeeRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @GetMapping("/me")
    public List<NotificationResponse> mine() {
        return notificationService.listForEmployee(ownEmployeeId());
    }

    @GetMapping("/me/unread-count")
    public Map<String, Long> unreadCount() {
        return Map.of("count", notificationService.unreadCount(ownEmployeeId()));
    }

    @PutMapping("/{id}/read")
    public NotificationResponse markRead(@PathVariable Long id) {
        return notificationService.markRead(ownEmployeeId(), id);
    }

    private Long ownEmployeeId() {
        CurrentUserPrincipal principal = currentUserProvider.get();
        return employeeRepository.findByUserId(principal.userId())
                .filter(e -> e.getBusiness().getId().equals(principal.businessId()))
                .orElseThrow(() -> new ResourceNotFoundException("Employee profile not found"))
                .getId();
    }
}
