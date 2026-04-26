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
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FleetService {

    private final TruckRepository truckRepository;
    private final DriverRepository driverRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public Truck addTruck(CreateTruckRequest request) {
        Truck truck = Truck.builder()
                .registrationNo(request.getRegistrationNo())
                .type(request.getType())
                .capacityTons(request.getCapacityTons())
                .refrigeration(request.getRefrigeration())
                .availabilityStatus(AvailabilityStatus.AVAILABLE)
                .build();
        
        return truckRepository.save(truck);
    }

    @Transactional
    public Driver addDriver(CreateDriverRequest request) {
        // Check if email already exists
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email is already registered");
        }

        // Create User account for the driver
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(UserRole.DRIVER)
                .active(true)
                .build();
        
        user = userRepository.save(user);

        // Create Driver profile
        Driver driver = Driver.builder()
                .name(request.getName())
                .phone(request.getPhone())
                .experienceLevel(request.getExperienceLevel())
                .availabilityStatus(AvailabilityStatus.AVAILABLE)
                .user(user)
                .build();

        return driverRepository.save(driver);
    }
}
