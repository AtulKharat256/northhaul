package com.northhaul.service;

import com.northhaul.dto.request.UpdateStatusRequest;
import com.northhaul.dto.response.ShipmentResponse;
import com.northhaul.entity.Shipment;
import com.northhaul.entity.StatusEvent;
import com.northhaul.enums.AvailabilityStatus;
import com.northhaul.enums.ShipmentStatus;
import com.northhaul.repository.DriverRepository;
import com.northhaul.repository.ShipmentRepository;
import com.northhaul.repository.StatusEventRepository;
import com.northhaul.repository.TruckRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TrackingService {

    private final ShipmentRepository shipmentRepository;
    private final StatusEventRepository statusEventRepository;
    private final AuditService auditService;
    private final ShipmentService shipmentService;
    private final DriverRepository driverRepository;
    private final TruckRepository truckRepository;

    @Transactional
    public ShipmentResponse updateStatus(Long shipmentId, UpdateStatusRequest request) {
        Shipment shipment = shipmentRepository.findById(shipmentId)
                .orElseThrow(() -> new RuntimeException("Shipment not found"));

        ShipmentStatus oldStatus = shipment.getStatus();
        ShipmentStatus newStatus = request.getStatus();

        // Basic state machine validation (very simplified for this tier)
        validateTransition(oldStatus, newStatus);

        shipment.setStatus(newStatus);
        
        // Save the event log (the append-only timeline)
        StatusEvent event = StatusEvent.builder()
                .shipment(shipment)
                .status(newStatus)
                .location(request.getLocation())
                .notes(request.getNotes())
                .updatedBy(1L)
                .build();
        
        statusEventRepository.save(event);

        // Also log the field change in the audit trail
        auditService.logChange(shipment, "status", oldStatus.name(), newStatus.name(), 1L);

        // If delivered or exception, free up the driver and truck
        if (newStatus == ShipmentStatus.DELIVERED || newStatus == ShipmentStatus.EXCEPTION) {
            if (shipment.getAssignedDriver() != null) {
                shipment.getAssignedDriver().setAvailabilityStatus(AvailabilityStatus.AVAILABLE);
                driverRepository.save(shipment.getAssignedDriver());
            }
            if (shipment.getAssignedTruck() != null) {
                shipment.getAssignedTruck().setAvailabilityStatus(AvailabilityStatus.AVAILABLE);
                truckRepository.save(shipment.getAssignedTruck());
            }
        }
        
        Shipment savedShipment = shipmentRepository.save(shipment);
        return shipmentService.mapToResponse(savedShipment);
    }

    public List<StatusEvent> getShipmentTimeline(Long shipmentId) {
        return statusEventRepository.findByShipmentIdOrderByTimestampAsc(shipmentId);
    }

    private void validateTransition(ShipmentStatus current, ShipmentStatus upcoming) {
        // Prevent going backwards in happy path, but allow EXCEPTION/DELAYED jumps
        if (current == ShipmentStatus.DELIVERED) {
            throw new RuntimeException("Cannot update status of a delivered shipment");
        }
        // Much more complex rules could go here based on requirements
    }
}
