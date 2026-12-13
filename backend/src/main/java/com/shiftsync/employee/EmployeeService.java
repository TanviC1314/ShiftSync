package com.shiftsync.employee;

import com.shiftsync.business.Business;
import com.shiftsync.business.BusinessRepository;
import com.shiftsync.common.exception.ConflictException;
import com.shiftsync.common.exception.ResourceNotFoundException;
import com.shiftsync.department.Department;
import com.shiftsync.department.DepartmentRepository;
import com.shiftsync.employee.dto.EmployeeContractRequest;
import com.shiftsync.employee.dto.EmployeeCreateRequest;
import com.shiftsync.employee.dto.EmployeeResponse;
import com.shiftsync.employee.dto.EmployeeUpdateRequest;
import com.shiftsync.location.Location;
import com.shiftsync.location.LocationRepository;
import com.shiftsync.role.Role;
import com.shiftsync.role.RoleRepository;
import com.shiftsync.user.User;
import com.shiftsync.user.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final EmployeeContractRepository contractRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final BusinessRepository businessRepository;
    private final LocationRepository locationRepository;
    private final DepartmentRepository departmentRepository;
    private final PasswordEncoder passwordEncoder;

    public EmployeeService(EmployeeRepository employeeRepository, EmployeeContractRepository contractRepository,
                            UserRepository userRepository, RoleRepository roleRepository,
                            BusinessRepository businessRepository, LocationRepository locationRepository,
                            DepartmentRepository departmentRepository, PasswordEncoder passwordEncoder) {
        this.employeeRepository = employeeRepository;
        this.contractRepository = contractRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.businessRepository = businessRepository;
        this.locationRepository = locationRepository;
        this.departmentRepository = departmentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public EmployeeResponse create(Long businessId, EmployeeCreateRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ConflictException("A user with email '" + request.email() + "' already exists");
        }
        Business business = businessRepository.findById(businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Business not found"));
        Role role = roleRepository.findByName(request.role())
                .orElseThrow(() -> new ResourceNotFoundException("Role not found"));
        Location location = resolveLocation(businessId, request.locationId());
        Department department = resolveDepartment(businessId, request.departmentId());

        User user = new User(business, role, request.email().toLowerCase(), passwordEncoder.encode(request.temporaryPassword()));
        userRepository.save(user);

        Employee employee = new Employee(user, business, location, department, request.fullName(), request.phone());
        employee.setHourlyRate(request.hourlyRate());
        employeeRepository.save(employee);

        EmployeeContract contract = new EmployeeContract(
                employee,
                request.contractType(),
                request.weeklyContractedHours(),
                request.maxWeeklyHours() != null ? request.maxWeeklyHours() : java.math.BigDecimal.valueOf(40),
                request.minRestHours() != null ? request.minRestHours() : java.math.BigDecimal.valueOf(11)
        );
        contractRepository.save(contract);

        return toResponse(employee, contract);
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse> listForBusiness(Long businessId) {
        return employeeRepository.findByBusinessIdOrderByFullNameAsc(businessId).stream()
                .map(employee -> toResponse(employee, currentContract(employee)))
                .toList();
    }

    @Transactional(readOnly = true)
    public EmployeeResponse getOne(Long businessId, Long employeeId) {
        Employee employee = getOwned(businessId, employeeId);
        return toResponse(employee, currentContract(employee));
    }

    @Transactional(readOnly = true)
    public EmployeeResponse getOwnProfile(Long businessId, Long userId) {
        Employee employee = employeeRepository.findByUserId(userId)
                .filter(e -> e.getBusiness().getId().equals(businessId))
                .orElseThrow(() -> new ResourceNotFoundException("Employee profile not found"));
        return toResponse(employee, currentContract(employee));
    }

    public EmployeeResponse update(Long businessId, Long employeeId, EmployeeUpdateRequest request) {
        Employee employee = getOwned(businessId, employeeId);
        employee.setFullName(request.fullName());
        employee.setPhone(request.phone());
        employee.setEmploymentStatus(request.employmentStatus());
        employee.setHourlyRate(request.hourlyRate());
        employee.setLocation(resolveLocation(businessId, request.locationId()));
        employee.setDepartment(resolveDepartment(businessId, request.departmentId()));
        return toResponse(employee, currentContract(employee));
    }

    public EmployeeResponse updateContract(Long businessId, Long employeeId, EmployeeContractRequest request) {
        Employee employee = getOwned(businessId, employeeId);
        EmployeeContract contract = currentContract(employee);
        if (contract == null) {
            contract = new EmployeeContract(employee, request.contractType(), request.weeklyContractedHours(),
                    request.maxWeeklyHours(), request.minRestHours());
        } else {
            contract.setContractType(request.contractType());
            contract.setWeeklyContractedHours(request.weeklyContractedHours());
            contract.setMaxWeeklyHours(request.maxWeeklyHours());
            contract.setMinRestHours(request.minRestHours());
        }
        contractRepository.save(contract);
        return toResponse(employee, contract);
    }

    private EmployeeContract currentContract(Employee employee) {
        return contractRepository
                .findFirstByEmployeeIdAndEffectiveToIsNullOrderByEffectiveFromDesc(employee.getId())
                .orElse(null);
    }

    private Location resolveLocation(Long businessId, Long locationId) {
        if (locationId == null) {
            return null;
        }
        return locationRepository.findByIdAndBusinessId(locationId, businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Location not found"));
    }

    private Department resolveDepartment(Long businessId, Long departmentId) {
        if (departmentId == null) {
            return null;
        }
        return departmentRepository.findByIdAndBusinessId(departmentId, businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
    }

    private Employee getOwned(Long businessId, Long employeeId) {
        return employeeRepository.findByIdAndBusinessId(employeeId, businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
    }

    private EmployeeResponse toResponse(Employee employee, EmployeeContract contract) {
        Location location = employee.getLocation();
        Department department = employee.getDepartment();
        return new EmployeeResponse(
                employee.getId(),
                employee.getFullName(),
                employee.getUser().getEmail(),
                employee.getPhone(),
                employee.getUser().getRole().getName(),
                employee.getEmploymentStatus(),
                employee.getHireDate(),
                location != null ? location.getId() : null,
                location != null ? location.getName() : null,
                department != null ? department.getId() : null,
                department != null ? department.getName() : null,
                employee.getHourlyRate(),
                contract != null ? contract.getContractType() : null,
                contract != null ? contract.getWeeklyContractedHours() : null,
                contract != null ? contract.getMaxWeeklyHours() : null,
                contract != null ? contract.getMinRestHours() : null
        );
    }
}
