package com.shiftsync.location;

import com.shiftsync.business.Business;
import com.shiftsync.business.BusinessRepository;
import com.shiftsync.common.exception.ConflictException;
import com.shiftsync.common.exception.ResourceNotFoundException;
import com.shiftsync.location.dto.LocationRequest;
import com.shiftsync.location.dto.LocationResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class LocationService {

    private final LocationRepository locationRepository;
    private final BusinessRepository businessRepository;

    public LocationService(LocationRepository locationRepository, BusinessRepository businessRepository) {
        this.locationRepository = locationRepository;
        this.businessRepository = businessRepository;
    }

    public LocationResponse create(Long businessId, LocationRequest request) {
        if (locationRepository.existsByBusinessIdAndNameIgnoreCase(businessId, request.name())) {
            throw new ConflictException("A location named '" + request.name() + "' already exists");
        }
        Business business = businessRepository.findById(businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Business not found"));
        String timezone = request.timezone() == null || request.timezone().isBlank()
                ? business.getTimezone() : request.timezone();
        Location location = new Location(business, request.name(), request.address(), timezone);
        return toResponse(locationRepository.save(location));
    }

    @Transactional(readOnly = true)
    public List<LocationResponse> listForBusiness(Long businessId) {
        return locationRepository.findByBusinessIdOrderByNameAsc(businessId).stream()
                .map(this::toResponse)
                .toList();
    }

    public LocationResponse update(Long businessId, Long locationId, LocationRequest request) {
        Location location = getOwned(businessId, locationId);
        location.setName(request.name());
        location.setAddress(request.address());
        if (request.timezone() != null && !request.timezone().isBlank()) {
            location.setTimezone(request.timezone());
        }
        return toResponse(location);
    }

    public void delete(Long businessId, Long locationId) {
        Location location = getOwned(businessId, locationId);
        locationRepository.delete(location);
    }

    private Location getOwned(Long businessId, Long locationId) {
        return locationRepository.findByIdAndBusinessId(locationId, businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Location not found"));
    }

    private LocationResponse toResponse(Location location) {
        return new LocationResponse(location.getId(), location.getName(), location.getAddress(), location.getTimezone());
    }
}
