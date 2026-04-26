package com.northhaul.repository;

import com.northhaul.entity.Truck;
import com.northhaul.enums.AvailabilityStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TruckRepository extends JpaRepository<Truck, Long> {
    List<Truck> findByAvailabilityStatus(AvailabilityStatus status);
}
