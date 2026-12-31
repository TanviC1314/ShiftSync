package com.shiftsync.swap;

import com.shiftsync.business.Business;
import com.shiftsync.business.BusinessRepository;
import com.shiftsync.common.exception.ConflictException;
import com.shiftsync.common.exception.ResourceNotFoundException;
import com.shiftsync.employee.Employee;
import com.shiftsync.employee.EmployeeRepository;
import com.shiftsync.notification.NotificationService;
import com.shiftsync.notification.NotificationType;
import com.shiftsync.shift.Shift;
import com.shiftsync.shift.ShiftRepository;
import com.shiftsync.swap.dto.ShiftSwapRequestPayload;
import com.shiftsync.swap.dto.ShiftSwapRequestResponse;
import com.shiftsync.user.User;
import com.shiftsync.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@Transactional
public class ShiftSwapRequestService {

    private final ShiftSwapRequestRepository swapRepository;
    private final BusinessRepository businessRepository;
    private final EmployeeRepository employeeRepository;
    private final ShiftRepository shiftRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public ShiftSwapRequestService(ShiftSwapRequestRepository swapRepository, BusinessRepository businessRepository,
                                    EmployeeRepository employeeRepository, ShiftRepository shiftRepository,
                                    UserRepository userRepository, NotificationService notificationService) {
        this.swapRepository = swapRepository;
        this.businessRepository = businessRepository;
        this.employeeRepository = employeeRepository;
        this.shiftRepository = shiftRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
    }

    public ShiftSwapRequestResponse create(Long businessId, Long requestingEmployeeId, ShiftSwapRequestPayload payload) {
        Business business = businessRepository.findById(businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Business not found"));
        Shift shift = shiftRepository.findByIdAndBusinessId(payload.shiftId(), businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Shift not found"));
        Employee requestingEmployee = employeeRepository.findByIdAndBusinessId(requestingEmployeeId, businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));

        if (shift.getEmployee() == null || !shift.getEmployee().getId().equals(requestingEmployeeId)) {
            throw new ConflictException("You can only request a swap for a shift assigned to you");
        }

        Employee targetEmployee = null;
        if (payload.targetEmployeeId() != null) {
            targetEmployee = employeeRepository.findByIdAndBusinessId(payload.targetEmployeeId(), businessId)
                    .orElseThrow(() -> new ResourceNotFoundException("Target employee not found"));
            if (targetEmployee.getId().equals(requestingEmployeeId)) {
                throw new ConflictException("You cannot offer a shift swap to yourself");
            }
        }

        ShiftSwapRequest request = new ShiftSwapRequest(business, shift, requestingEmployee, targetEmployee);
        return toResponse(swapRepository.save(request));
    }

    @Transactional(readOnly = true)
    public List<ShiftSwapRequestResponse> listForEmployee(Long employeeId) {
        return swapRepository.findByRequestingEmployeeIdOrderByCreatedAtDesc(employeeId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ShiftSwapRequestResponse> listForBusiness(Long businessId) {
        return swapRepository.findByBusinessIdOrderByCreatedAtDesc(businessId).stream()
                .map(this::toResponse)
                .toList();
    }

    public ShiftSwapRequestResponse approve(Long businessId, Long requestId, Long decidingUserId) {
        ShiftSwapRequest request = swapRepository.findByIdAndBusinessId(requestId, businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Shift swap request not found"));
        requirePending(request);

        Shift shift = request.getShift();
        shift.setEmployee(request.getTargetEmployee());

        markDecided(request, SwapStatus.APPROVED, decidingUserId);

        notificationService.notify(request.getBusiness(), request.getRequestingEmployee(),
                NotificationType.SWAP_APPROVED, "Your shift swap request was approved.");
        if (request.getTargetEmployee() != null) {
            notificationService.notify(request.getBusiness(), request.getTargetEmployee(),
                    NotificationType.SWAP_APPROVED, "You've been assigned a shift via a swap.");
        }

        return toResponse(request);
    }

    public ShiftSwapRequestResponse reject(Long businessId, Long requestId, Long decidingUserId) {
        ShiftSwapRequest request = swapRepository.findByIdAndBusinessId(requestId, businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Shift swap request not found"));
        requirePending(request);
        markDecided(request, SwapStatus.REJECTED, decidingUserId);

        notificationService.notify(request.getBusiness(), request.getRequestingEmployee(),
                NotificationType.SWAP_REJECTED, "Your shift swap request was rejected.");

        return toResponse(request);
    }

    private void requirePending(ShiftSwapRequest request) {
        if (request.getStatus() != SwapStatus.PENDING) {
            throw new ConflictException("This swap request has already been decided");
        }
    }

    private void markDecided(ShiftSwapRequest request, SwapStatus status, Long decidingUserId) {
        User decidingUser = userRepository.findById(decidingUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        request.setStatus(status);
        request.setDecidedBy(decidingUser);
        request.setDecidedAt(Instant.now());
    }

    private ShiftSwapRequestResponse toResponse(ShiftSwapRequest request) {
        Employee target = request.getTargetEmployee();
        return new ShiftSwapRequestResponse(
                request.getId(),
                request.getShift().getId(),
                request.getRequestingEmployee().getId(),
                request.getRequestingEmployee().getFullName(),
                target != null ? target.getId() : null,
                target != null ? target.getFullName() : null,
                request.getStatus()
        );
    }
}
