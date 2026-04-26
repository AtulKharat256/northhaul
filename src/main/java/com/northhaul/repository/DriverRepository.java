package com.northhaul.repository;

import com.northhaul.entity.Driver;
import com.northhaul.enums.AvailabilityStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface DriverRepository extends JpaRepository<Driver, Long> {
    List<Driver> findByAvailabilityStatus(AvailabilityStatus status);
    Optional<Driver> findByUserId(Long userId);
}
