package com.shiftsync.business;

import com.shiftsync.business.dto.BusinessResponse;
import com.shiftsync.common.exception.ResourceNotFoundException;
import com.shiftsync.security.CurrentUserProvider;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/businesses/me")
public class BusinessController {

    private final BusinessRepository businessRepository;
    private final CurrentUserProvider currentUserProvider;

    public BusinessController(BusinessRepository businessRepository, CurrentUserProvider currentUserProvider) {
        this.businessRepository = businessRepository;
        this.currentUserProvider = currentUserProvider;
    }

    @GetMapping
    public BusinessResponse get() {
        return toResponse(findOwn());
    }

    @PutMapping
    @PreAuthorize("hasRole('OWNER')")
    public BusinessResponse update(@Valid @RequestBody UpdateBusinessRequest request) {
        Business business = findOwn();
        business.setName(request.name());
        if (request.timezone() != null && !request.timezone().isBlank()) {
            business.setTimezone(request.timezone());
        }
        return toResponse(business);
    }

    private Business findOwn() {
        return businessRepository.findById(currentUserProvider.get().businessId())
                .orElseThrow(() -> new ResourceNotFoundException("Business not found"));
    }

    private BusinessResponse toResponse(Business business) {
        return new BusinessResponse(business.getId(), business.getName(), business.getSlug(), business.getTimezone());
    }

    public record UpdateBusinessRequest(
            @NotBlank @Size(max = 150) String name,
            @Size(max = 64) String timezone
    ) {
    }
}
