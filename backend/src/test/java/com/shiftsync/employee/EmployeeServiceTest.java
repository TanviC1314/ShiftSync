package com.shiftsync.employee;

import com.shiftsync.business.BusinessRepository;
import com.shiftsync.department.DepartmentRepository;
import com.shiftsync.employee.dto.EmployeeCreateRequest;
import com.shiftsync.location.LocationRepository;
import com.shiftsync.role.RoleName;
import com.shiftsync.role.RoleRepository;
import com.shiftsync.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;
    @Mock
    private EmployeeContractRepository contractRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private BusinessRepository businessRepository;
    @Mock
    private LocationRepository locationRepository;
    @Mock
    private DepartmentRepository departmentRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    @Test
    void create_rejectsDuplicateEmail() {
        EmployeeService service = new EmployeeService(employeeRepository, contractRepository, userRepository,
                roleRepository, businessRepository, locationRepository, departmentRepository, passwordEncoder);

        when(userRepository.existsByEmailIgnoreCase("staff@corner.cafe")).thenReturn(true);

        EmployeeCreateRequest request = new EmployeeCreateRequest(
                "Staff Member", "staff@corner.cafe", null, "TempPass1", RoleName.STAFF,
                null, null, ContractType.PART_TIME, BigDecimal.valueOf(20), null, null, null);

        assertThatThrownBy(() -> service.create(1L, request))
                .isInstanceOf(com.shiftsync.common.exception.ConflictException.class);
    }

    @Test
    void create_rejectsUnknownBusiness() {
        EmployeeService service = new EmployeeService(employeeRepository, contractRepository, userRepository,
                roleRepository, businessRepository, locationRepository, departmentRepository, passwordEncoder);

        lenient().when(userRepository.existsByEmailIgnoreCase("staff@corner.cafe")).thenReturn(false);
        when(businessRepository.findById(99L)).thenReturn(Optional.empty());

        EmployeeCreateRequest request = new EmployeeCreateRequest(
                "Staff Member", "staff@corner.cafe", null, "TempPass1", RoleName.STAFF,
                null, null, ContractType.PART_TIME, BigDecimal.valueOf(20), null, null, null);

        assertThatThrownBy(() -> service.create(99L, request))
                .isInstanceOf(com.shiftsync.common.exception.ResourceNotFoundException.class);
    }
}
