package com.northhaul.repository;

import com.northhaul.entity.Shipment;
import com.northhaul.enums.ShipmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ShipmentRepository extends JpaRepository<Shipment, Long> {
    Optional<Shipment> findByReferenceNo(String referenceNo);
    List<Shipment> findByStatus(ShipmentStatus status);
    List<Shipment> findByAssignedDriverId(Long driverId);
    long countByStatus(ShipmentStatus status);
}
