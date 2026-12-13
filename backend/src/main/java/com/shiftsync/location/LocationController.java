package com.shiftsync.location;

import com.shiftsync.location.dto.LocationRequest;
import com.shiftsync.location.dto.LocationResponse;
import com.shiftsync.security.CurrentUserProvider;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/locations")
public class LocationController {

    private final LocationService locationService;
    private final CurrentUserProvider currentUserProvider;

    public LocationController(LocationService locationService, CurrentUserProvider currentUserProvider) {
        this.locationService = locationService;
        this.currentUserProvider = currentUserProvider;
    }

    @GetMapping
    public List<LocationResponse> list() {
        return locationService.listForBusiness(currentUserProvider.get().businessId());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public LocationResponse create(@Valid @RequestBody LocationRequest request) {
        return locationService.create(currentUserProvider.get().businessId(), request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public LocationResponse update(@PathVariable Long id, @Valid @RequestBody LocationRequest request) {
        return locationService.update(currentUserProvider.get().businessId(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('OWNER')")
    public void delete(@PathVariable Long id) {
        locationService.delete(currentUserProvider.get().businessId(), id);
    }
}
