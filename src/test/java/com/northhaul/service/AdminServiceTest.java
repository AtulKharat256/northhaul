package com.northhaul.service;

import com.northhaul.dto.request.CreateStaffRequest;
import com.northhaul.entity.User;
import com.northhaul.enums.UserRole;
import com.northhaul.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AdminService Unit Tests")
class AdminServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AdminService adminService;

    private User opsUser;
    private User dispatchUser;
    private User driverUser;

    @BeforeEach
    void setUp() {
        opsUser = User.builder().id(1L).email("ops@test.com").role(UserRole.OPERATIONS).active(true).build();
        dispatchUser = User.builder().id(2L).email("dp@test.com").role(UserRole.DISPATCHER).active(true).build();
        driverUser = User.builder().id(3L).email("driver@test.com").role(UserRole.DRIVER).active(true).build();
    }

    @Test
    @DisplayName("TC-A01: getAllStaff returns only STAFF roles")
    void getAllStaff_returnsOnlyStaffRoles() {
        when(userRepository.findAll()).thenReturn(List.of(opsUser, dispatchUser, driverUser));

        List<User> staff = adminService.getAllStaff();

        assertThat(staff).hasSize(2);
        assertThat(staff).containsExactlyInAnyOrder(opsUser, dispatchUser);
    }

    @Test
    @DisplayName("TC-A02: createStaff successfully creates user")
    void createStaff_success() {
        CreateStaffRequest request = new CreateStaffRequest();
        request.setName("New Ops");
        request.setEmail("newops@test.com");
        request.setPassword("pass123");
        request.setRole(UserRole.OPERATIONS);

        when(userRepository.findByEmail("newops@test.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("pass123")).thenReturn("encodedPass");
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        User created = adminService.createStaff(request);

        assertThat(created.getEmail()).isEqualTo("newops@test.com");
        assertThat(created.getPassword()).isEqualTo("encodedPass");
        assertThat(created.isActive()).isTrue();
    }

    @Test
    @DisplayName("TC-A03: createStaff throws exception if email exists")
    void createStaff_emailExists_throwsException() {
        CreateStaffRequest request = new CreateStaffRequest();
        request.setEmail("ops@test.com");

        when(userRepository.findByEmail("ops@test.com")).thenReturn(Optional.of(opsUser));

        assertThatThrownBy(() -> adminService.createStaff(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Email is already registered");
    }

    @Test
    @DisplayName("TC-A04: deactivateStaff successfully sets active to false")
    void deactivateStaff_success() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(opsUser));
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        adminService.deactivateStaff(1L);

        assertThat(opsUser.isActive()).isFalse();
        verify(userRepository).save(opsUser);
    }
}
