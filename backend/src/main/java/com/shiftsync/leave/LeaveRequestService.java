package com.shiftsync.leave;

import com.shiftsync.business.Business;
import com.shiftsync.business.BusinessRepository;
import com.shiftsync.common.exception.ConflictException;
import com.shiftsync.common.exception.ResourceNotFoundException;
import com.shiftsync.employee.Employee;
import com.shiftsync.employee.EmployeeRepository;
import com.shiftsync.leave.dto.LeaveRequestPayload;
import com.shiftsync.leave.dto.LeaveRequestResponse;
import com.shiftsync.notification.NotificationService;
import com.shiftsync.notification.NotificationType;
import com.shiftsync.user.User;
import com.shiftsync.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@Transactional
public class LeaveRequestService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final BusinessRepository businessRepository;
    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public LeaveRequestService(LeaveRequestRepository leaveRequestRepository, BusinessRepository businessRepository,
                                EmployeeRepository employeeRepository, UserRepository userRepository,
                                NotificationService notificationService) {
        this.leaveRequestRepository = leaveRequestRepository;
        this.businessRepository = businessRepository;
        this.employeeRepository = employeeRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    public LeaveRequestResponse create(Long businessId, Long employeeId, LeaveRequestPayload payload) {
        if (payload.endsOn().isBefore(payload.startsOn())) {
            throw new ConflictException("Leave end date cannot be before the start date");
        }
        Business business = businessRepository.findById(businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Business not found"));
        Employee employee = employeeRepository.findByIdAndBusinessId(employeeId, businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

        LeaveRequest request = new LeaveRequest(business, employee, payload.startsOn(), payload.endsOn(),
                payload.reason());
        return toResponse(leaveRequestRepository.save(request));
    }

    @Transactional(readOnly = true)
    public List<LeaveRequestResponse> listForEmployee(Long employeeId) {
        return leaveRequestRepository.findByEmployeeIdOrderByStartsOnDesc(employeeId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<LeaveRequestResponse> listForBusiness(Long businessId) {
        return leaveRequestRepository.findByBusinessIdOrderByStartsOnDesc(businessId).stream()
                .map(this::toResponse)
                .toList();
    }

    public LeaveRequestResponse decide(Long businessId, Long requestId, Long decidingUserId, LeaveStatus decision) {
        LeaveRequest request = leaveRequestRepository.findByIdAndBusinessId(requestId, businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Leave request not found"));
        if (request.getStatus() != LeaveStatus.PENDING) {
            throw new ConflictException("This leave request has already been decided");
        }
        User decidingUser = userRepository.findById(decidingUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        request.setStatus(decision);
        request.setDecidedBy(decidingUser);
        request.setDecidedAt(Instant.now());

        NotificationType type = decision == LeaveStatus.APPROVED ? NotificationType.LEAVE_APPROVED
                : NotificationType.LEAVE_REJECTED;
        String verb = decision == LeaveStatus.APPROVED ? "approved" : "rejected";
        notificationService.notify(request.getBusiness(), request.getEmployee(), type,
                "Your leave request for " + request.getStartsOn() + " to " + request.getEndsOn() + " was " + verb + ".");

        return toResponse(request);
    }

    private LeaveRequestResponse toResponse(LeaveRequest request) {
        return new LeaveRequestResponse(
                request.getId(),
                request.getEmployee().getId(),
                request.getEmployee().getFullName(),
                request.getStartsOn(),
                request.getEndsOn(),
                request.getReason(),
                request.getStatus()
        );
    }
}
