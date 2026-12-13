package com.shiftsync.auth;

import com.shiftsync.auth.dto.AuthResponse;
import com.shiftsync.auth.dto.LoginRequest;
import com.shiftsync.auth.dto.RegisterBusinessRequest;
import com.shiftsync.business.Business;
import com.shiftsync.business.BusinessRepository;
import com.shiftsync.employee.Employee;
import com.shiftsync.employee.EmployeeContractRepository;
import com.shiftsync.employee.EmployeeRepository;
import com.shiftsync.role.Role;
import com.shiftsync.role.RoleName;
import com.shiftsync.role.RoleRepository;
import com.shiftsync.security.JwtService;
import com.shiftsync.user.User;
import com.shiftsync.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.lang.reflect.Field;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private BusinessRepository businessRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private EmployeeRepository employeeRepository;
    @Mock
    private EmployeeContractRepository employeeContractRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private JwtService jwtService;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(businessRepository, roleRepository, userRepository, employeeRepository,
                employeeContractRepository, passwordEncoder, jwtService);
    }

    @Test
    void registerBusiness_createsOwnerAndReturnsToken() throws Exception {
        RegisterBusinessRequest request = new RegisterBusinessRequest(
                "Corner Cafe", "Jamie Owner", "owner@corner.cafe", "SuperSecret1", "UTC");

        when(userRepository.existsByEmailIgnoreCase("owner@corner.cafe")).thenReturn(false);
        when(roleRepository.findByName(RoleName.OWNER)).thenReturn(Optional.of(new Role(RoleName.OWNER)));
        when(passwordEncoder.encode("SuperSecret1")).thenReturn("hashed");
        when(jwtService.generateAccessToken(any(), any(), anyString(), any())).thenReturn("token-123");
        when(jwtService.getAccessTokenTtlSeconds()).thenReturn(3600L);

        AuthResponse response = authService.registerBusiness(request);

        assertThat(response.accessToken()).isEqualTo("token-123");
        assertThat(response.role()).isEqualTo(RoleName.OWNER);
        assertThat(response.fullName()).isEqualTo("Jamie Owner");

        ArgumentCaptor<Business> businessCaptor = ArgumentCaptor.forClass(Business.class);
        verify(businessRepository).save(businessCaptor.capture());
        assertThat(businessCaptor.getValue().getName()).isEqualTo("Corner Cafe");

        verify(userRepository).save(any(User.class));
        verify(employeeRepository).save(any(Employee.class));
        verify(employeeContractRepository).save(any());
    }

    @Test
    void registerBusiness_rejectsDuplicateEmail() {
        RegisterBusinessRequest request = new RegisterBusinessRequest(
                "Corner Cafe", "Jamie Owner", "owner@corner.cafe", "SuperSecret1", "UTC");
        when(userRepository.existsByEmailIgnoreCase("owner@corner.cafe")).thenReturn(true);

        assertThatThrownBy(() -> authService.registerBusiness(request))
                .isInstanceOf(com.shiftsync.common.exception.ConflictException.class);
    }

    @Test
    void login_withWrongPassword_throwsBadCredentials() throws Exception {
        LoginRequest request = new LoginRequest("owner@corner.cafe", "wrong-password");
        User user = buildUser();
        when(userRepository.findByEmailIgnoreCase("owner@corner.cafe")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong-password", "hashed")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    void login_withCorrectPassword_returnsToken() throws Exception {
        LoginRequest request = new LoginRequest("owner@corner.cafe", "SuperSecret1");
        User user = buildUser();
        when(userRepository.findByEmailIgnoreCase("owner@corner.cafe")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("SuperSecret1", "hashed")).thenReturn(true);
        when(employeeRepository.findByUserId(any())).thenReturn(Optional.empty());
        when(jwtService.generateAccessToken(any(), any(), anyString(), any())).thenReturn("token-abc");
        when(jwtService.getAccessTokenTtlSeconds()).thenReturn(3600L);

        AuthResponse response = authService.login(request);

        assertThat(response.accessToken()).isEqualTo("token-abc");
    }

    private User buildUser() throws Exception {
        Business business = new Business("Corner Cafe", "corner-cafe-abc123", "UTC");
        setId(business, Business.class, 1L);
        Role role = new Role(RoleName.OWNER);
        setId(role, Role.class, 1L);
        User user = new User(business, role, "owner@corner.cafe", "hashed");
        setId(user, User.class, 1L);
        return user;
    }

    private void setId(Object target, Class<?> type, Long id) throws Exception {
        Field field = type.getDeclaredField("id");
        field.setAccessible(true);
        field.set(target, id);
    }
}
