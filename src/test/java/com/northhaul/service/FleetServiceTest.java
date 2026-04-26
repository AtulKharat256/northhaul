package com.northhaul.service;

import com.northhaul.dto.request.CreateDriverRequest;
import com.northhaul.dto.request.CreateTruckRequest;
import com.northhaul.entity.Driver;
import com.northhaul.entity.Truck;
import com.northhaul.entity.User;
import com.northhaul.enums.AvailabilityStatus;
import com.northhaul.enums.UserRole;
import com.northhaul.repository.DriverRepository;
import com.northhaul.repository.TruckRepository;
import com.northhaul.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("FleetService Unit Tests")
class FleetServiceTest {

    @Mock
    private TruckRepository truckRepository;

    @Mock
    private DriverRepository driverRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private FleetService fleetService;

    private CreateTruckRequest truckRequest;
    private CreateDriverRequest driverRequest;

    @BeforeEach
    void setUp() {
        truckRequest = new CreateTruckRequest();
        truckRequest.setRegistrationNo("MH-01-AB-5678");
        truckRequest.setType("container");
        truckRequest.setCapacityTons(15.0);
        truckRequest.setRefrigeration(false);

        driverRequest = new CreateDriverRequest();
        driverRequest.setName("Suresh Patel");
        driverRequest.setEmail("suresh@northhaul.com");
        driverRequest.setPhone("9988776655");
        driverRequest.setPassword("password123");
        driverRequest.setExperienceLevel("senior");
    }

    // ───────────────────── ADD TRUCK ─────────────────────

    @Test
    @DisplayName("TC-F01: addTruck - should save truck with AVAILABLE status")
    void addTruck_success_savesWithAvailableStatus() {
        Truck savedTruck = Truck.builder()
                .id(1L)
                .registrationNo("MH-01-AB-5678")
                .type("container")
                .capacityTons(15.0)
                .availabilityStatus(AvailabilityStatus.AVAILABLE)
                .build();

        when(truckRepository.save(any(Truck.class))).thenReturn(savedTruck);

        Truck result = fleetService.addTruck(truckRequest);

        assertThat(result).isNotNull();
        assertThat(result.getRegistrationNo()).isEqualTo("MH-01-AB-5678");
        assertThat(result.getAvailabilityStatus()).isEqualTo(AvailabilityStatus.AVAILABLE);
        verify(truckRepository, times(1)).save(any(Truck.class));
    }

    @Test
    @DisplayName("TC-F02: addTruck - should persist correct truck type and capacity")
    void addTruck_correctFields_arePersistedProperly() {
        when(truckRepository.save(any(Truck.class))).thenAnswer(inv -> {
            Truck t = inv.getArgument(0);
            t.setId(2L);
            return t;
        });

        Truck result = fleetService.addTruck(truckRequest);

        assertThat(result.getType()).isEqualTo("container");
        assertThat(result.getCapacityTons()).isEqualTo(15.0);
    }

    // ───────────────────── ADD DRIVER ─────────────────────

    @Test
    @DisplayName("TC-F03: addDriver - should create User account and Driver profile")
    void addDriver_success_createsUserAndDriver() {
        User savedUser = User.builder()
                .id(1L).name("Suresh Patel").email("suresh@northhaul.com")
                .phone("9988776655").role(UserRole.DRIVER).active(true).build();

        Driver savedDriver = Driver.builder()
                .id(10L).name("Suresh Patel").phone("9988776655")
                .experienceLevel("senior").availabilityStatus(AvailabilityStatus.AVAILABLE)
                .user(savedUser).build();

        when(userRepository.findByEmail("suresh@northhaul.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("password123")).thenReturn("$2a$10$encoded");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(driverRepository.save(any(Driver.class))).thenReturn(savedDriver);

        Driver result = fleetService.addDriver(driverRequest);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Suresh Patel");
        assertThat(result.getAvailabilityStatus()).isEqualTo(AvailabilityStatus.AVAILABLE);
        assertThat(result.getUser().getRole()).isEqualTo(UserRole.DRIVER);

        verify(userRepository, times(1)).save(any(User.class));
        verify(driverRepository, times(1)).save(any(Driver.class));
    }

    @Test
    @DisplayName("TC-F04: addDriver - duplicate email throws IllegalArgumentException")
    void addDriver_duplicateEmail_throwsException() {
        User existingUser = User.builder()
                .id(99L).email("suresh@northhaul.com").build();

        when(userRepository.findByEmail("suresh@northhaul.com")).thenReturn(Optional.of(existingUser));

        assertThatThrownBy(() -> fleetService.addDriver(driverRequest))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Email is already registered");

        // Verify driver was never created
        verify(driverRepository, never()).save(any(Driver.class));
    }

    @Test
    @DisplayName("TC-F05: addDriver - password is encoded before saving")
    void addDriver_passwordIsEncoded_beforeSave() {
        User savedUser = User.builder().id(1L).email("suresh@northhaul.com").role(UserRole.DRIVER).active(true).build();
        Driver savedDriver = Driver.builder().id(1L).name("Suresh Patel").availabilityStatus(AvailabilityStatus.AVAILABLE).build();

        when(userRepository.findByEmail(any())).thenReturn(Optional.empty());
        when(passwordEncoder.encode("password123")).thenReturn("$2a$10$hashedPassword");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(driverRepository.save(any(Driver.class))).thenReturn(savedDriver);

        fleetService.addDriver(driverRequest);

        // Verify the password stored is the encoded one
        verify(userRepository).save(argThat(u -> u.getPassword().equals("$2a$10$hashedPassword")));
    }
}
