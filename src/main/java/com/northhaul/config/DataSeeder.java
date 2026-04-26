package com.northhaul.config;

import com.northhaul.entity.Client;
import com.northhaul.entity.Driver;
import com.northhaul.entity.Truck;
import com.northhaul.entity.User;
import com.northhaul.enums.UserRole;
import com.northhaul.repository.ClientRepository;
import com.northhaul.repository.DriverRepository;
import com.northhaul.repository.TruckRepository;
import com.northhaul.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ClientRepository clientRepository;
    private final DriverRepository driverRepository;
    private final TruckRepository truckRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        log.info("=== Running data seeder checks ===");

        if (userRepository.count() == 0) {
            String encodedPassword = passwordEncoder.encode("root123");
            log.info("Seeding Users...");

            userRepository.save(User.builder()
                    .name("Alice Operations").email("ops@northhaul.com")
                    .password(encodedPassword).role(UserRole.OPERATIONS).active(true).build());

            userRepository.save(User.builder()
                    .name("Bob Dispatcher").email("dp@northhaul.com")
                    .password(encodedPassword).role(UserRole.DISPATCHER).active(true).build());

            userRepository.save(User.builder()
                    .name("Mr. Manager").email("mgr@northhaul.com")
                    .password(encodedPassword).role(UserRole.MANAGER).active(true).build());

            User john = userRepository.save(User.builder()
                    .name("John Driver").email("john@driver.com")
                    .password(encodedPassword).role(UserRole.DRIVER).active(true).build());
            
            clientRepository.save(Client.builder()
                    .clientName("Acme Corp").contactInfo("contact@acme.com / 555-1234").build());
        }

        if (truckRepository.count() == 0) {
            log.info("Seeding Trucks...");
            truckRepository.save(Truck.builder().registrationNo("MH-12-AB-1234").type("Flatbed").capacityTons(15.0).refrigeration(false).build());
            truckRepository.save(Truck.builder().registrationNo("MH-14-CD-5678").type("Refrigerated").capacityTons(10.0).refrigeration(true).build());
            truckRepository.save(Truck.builder().registrationNo("MH-04-EF-9012").type("Container").capacityTons(20.0).refrigeration(false).build());
        }

        if (driverRepository.count() == 0) {
            log.info("Seeding Drivers...");
            User driverUser = userRepository.findByEmail("john@driver.com").orElse(null);
            
            driverRepository.save(Driver.builder()
                    .name("John Driver")
                    .phone("9876543210")
                    .experienceLevel("Senior")
                    .user(driverUser)
                    .build());

            driverRepository.save(Driver.builder()
                    .name("Alex Pro")
                    .phone("9998887776")
                    .experienceLevel("Mid")
                    .build());
        }

        log.info("=== Data Seeder completed ===");
    }
}
