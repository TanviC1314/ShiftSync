package com.shiftsync.department;

import com.shiftsync.business.Business;
import com.shiftsync.business.BusinessRepository;
import com.shiftsync.common.exception.ResourceNotFoundException;
import com.shiftsync.department.dto.DepartmentRequest;
import com.shiftsync.department.dto.DepartmentResponse;
import com.shiftsync.location.Location;
import com.shiftsync.location.LocationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final BusinessRepository businessRepository;
    private final LocationRepository locationRepository;

    public DepartmentService(DepartmentRepository departmentRepository, BusinessRepository businessRepository,
                              LocationRepository locationRepository) {
        this.departmentRepository = departmentRepository;
        this.businessRepository = businessRepository;
        this.locationRepository = locationRepository;
    }

    public DepartmentResponse create(Long businessId, DepartmentRequest request) {
        Business business = businessRepository.findById(businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Business not found"));
        Location location = resolveLocation(businessId, request.locationId());
        Department department = new Department(business, location, request.name());
        return toResponse(departmentRepository.save(department));
    }

    @Transactional(readOnly = true)
    public List<DepartmentResponse> listForBusiness(Long businessId) {
        return departmentRepository.findByBusinessIdOrderByNameAsc(businessId).stream()
                .map(this::toResponse)
                .toList();
    }

    public DepartmentResponse update(Long businessId, Long departmentId, DepartmentRequest request) {
        Department department = getOwned(businessId, departmentId);
        department.setName(request.name());
        department.setLocation(resolveLocation(businessId, request.locationId()));
        return toResponse(department);
    }

    public void delete(Long businessId, Long departmentId) {
        departmentRepository.delete(getOwned(businessId, departmentId));
    }

    private Location resolveLocation(Long businessId, Long locationId) {
        if (locationId == null) {
            return null;
        }
        return locationRepository.findByIdAndBusinessId(locationId, businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Location not found"));
    }

    private Department getOwned(Long businessId, Long departmentId) {
        return departmentRepository.findByIdAndBusinessId(departmentId, businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
    }

    private DepartmentResponse toResponse(Department department) {
        Location location = department.getLocation();
        return new DepartmentResponse(
                department.getId(),
                department.getName(),
                location != null ? location.getId() : null,
                location != null ? location.getName() : null
        );
    }
}
