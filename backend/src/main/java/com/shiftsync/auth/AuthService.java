package com.shiftsync.auth;

import com.shiftsync.auth.dto.AuthResponse;
import com.shiftsync.auth.dto.LoginRequest;
import com.shiftsync.auth.dto.RegisterBusinessRequest;
import com.shiftsync.business.Business;
import com.shiftsync.business.BusinessRepository;
import com.shiftsync.business.SlugGenerator;
import com.shiftsync.common.exception.ConflictException;
import com.shiftsync.common.exception.ResourceNotFoundException;
import com.shiftsync.employee.ContractType;
import com.shiftsync.employee.Employee;
import com.shiftsync.employee.EmployeeContract;
import com.shiftsync.employee.EmployeeContractRepository;
import com.shiftsync.employee.EmployeeRepository;
import com.shiftsync.role.Role;
import com.shiftsync.role.RoleName;
import com.shiftsync.role.RoleRepository;
import com.shiftsync.security.JwtService;
import com.shiftsync.user.User;
import com.shiftsync.user.UserRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;

@Service
@Transactional
public class AuthService {

    private final BusinessRepository businessRepository;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final EmployeeContractRepository employeeContractRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(BusinessRepository businessRepository, RoleRepository roleRepository,
                        UserRepository userRepository, EmployeeRepository employeeRepository,
                        EmployeeContractRepository employeeContractRepository, PasswordEncoder passwordEncoder,
                        JwtService jwtService) {
        this.businessRepository = businessRepository;
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.employeeRepository = employeeRepository;
        this.employeeContractRepository = employeeContractRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AuthResponse registerBusiness(RegisterBusinessRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ConflictException("A user with email '" + request.email() + "' already exists");
        }
        String timezone = request.timezone() == null || request.timezone().isBlank() ? "UTC" : request.timezone();
        Business business = new Business(request.businessName(), SlugGenerator.fromName(request.businessName()), timezone);
        businessRepository.save(business);

        Role ownerRole = roleRepository.findByName(RoleName.OWNER)
                .orElseThrow(() -> new ResourceNotFoundException("OWNER role not seeded"));

        User owner = new User(business, ownerRole, request.email().toLowerCase(),
                passwordEncoder.encode(request.password()));
        userRepository.save(owner);

        Employee employee = new Employee(owner, business, null, null, request.ownerFullName(), null);
        employeeRepository.save(employee);

        EmployeeContract contract = new EmployeeContract(employee, ContractType.FULL_TIME,
                BigDecimal.valueOf(40), BigDecimal.valueOf(40), BigDecimal.valueOf(11));
        employeeContractRepository.save(contract);

        return buildAuthResponse(owner, business, request.ownerFullName());
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmailIgnoreCase(request.email())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));
        if (!user.isActive()) {
            throw new BadCredentialsException("This account has been deactivated");
        }
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid email or password");
        }
        user.setLastLoginAt(Instant.now());

        String fullName = employeeRepository.findByUserId(user.getId())
                .map(Employee::getFullName)
                .orElse(user.getEmail());

        return buildAuthResponse(user, user.getBusiness(), fullName);
    }

    private AuthResponse buildAuthResponse(User user, Business business, String fullName) {
        String token = jwtService.generateAccessToken(user.getId(), business.getId(), user.getEmail(), user.getRole().getName());
        return new AuthResponse(
                token,
                jwtService.getAccessTokenTtlSeconds(),
                user.getId(),
                business.getId(),
                business.getName(),
                user.getEmail(),
                fullName,
                user.getRole().getName()
        );
    }
}
