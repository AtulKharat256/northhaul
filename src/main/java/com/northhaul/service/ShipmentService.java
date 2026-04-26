package com.northhaul.service;

import com.northhaul.dto.request.CreateShipmentRequest;
import com.northhaul.dto.request.UpdateShipmentRequest;
import com.northhaul.dto.response.ShipmentResponse;
import com.northhaul.entity.AuditEntry;
import com.northhaul.entity.Client;
import com.northhaul.entity.Shipment;
import com.northhaul.repository.AuditEntryRepository;
import com.northhaul.repository.ClientRepository;
import com.northhaul.repository.ShipmentRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ShipmentService {

    private final ShipmentRepository shipmentRepository;
    private final ClientRepository clientRepository;
    private final AuditEntryRepository auditEntryRepository;
    private final com.northhaul.repository.UserRepository userRepository;

    @Transactional
    public ShipmentResponse createShipment(CreateShipmentRequest request) {
        Client client = null;
        if (request.getClientId() != null) {
            client = clientRepository.findById(request.getClientId())
                    .orElseThrow(() -> new RuntimeException("Client not found"));
        }

        Shipment shipment = Shipment.builder()
                .referenceNo(generateReferenceNo())
                .client(client)
                .pickupLocation(request.getPickupLocation())
                .goodsType(request.getGoodsType())
                .priority(request.getPriority())
                .specialInstructions(request.getSpecialInstructions())
                .build();

        if (request.getDeliveryLocation() != null && !request.getDeliveryLocation().isBlank()) {
            com.northhaul.entity.DeliveryStop stop = com.northhaul.entity.DeliveryStop.builder()
                    .shipment(shipment)
                    .location(request.getDeliveryLocation())
                    .sequenceOrder(1)
                    .status("pending")
                    .build();
            shipment.getDeliveryStops().add(stop);
        }

        Shipment savedShipment = shipmentRepository.save(shipment);
        return mapToResponse(savedShipment);
    }

    public List<ShipmentResponse> getAllShipments() {
        return shipmentRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public ShipmentResponse getShipmentById(Long id) {
        Shipment shipment = shipmentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Shipment not found"));
        return mapToResponse(shipment);
    }

    @Transactional
    public ShipmentResponse updateShipmentDetails(Long id, UpdateShipmentRequest request, String username) {
        Shipment shipment = shipmentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Shipment not found"));

        Long userId = userRepository.findByEmail(username).map(com.northhaul.entity.User::getId).orElse(0L);

        // Audit Trail check
        if (!shipment.getPickupLocation().equals(request.getPickupLocation())) {
            auditEntryRepository.save(AuditEntry.builder().shipment(shipment).changedField("Pickup Location").oldValue(shipment.getPickupLocation()).newValue(request.getPickupLocation()).changedBy(userId).build());
            shipment.setPickupLocation(request.getPickupLocation());
        }
        if (!shipment.getGoodsType().equals(request.getGoodsType())) {
            auditEntryRepository.save(AuditEntry.builder().shipment(shipment).changedField("Goods Type").oldValue(shipment.getGoodsType()).newValue(request.getGoodsType()).changedBy(userId).build());
            shipment.setGoodsType(request.getGoodsType());
        }
        if (shipment.getPriority() != request.getPriority()) {
            auditEntryRepository.save(AuditEntry.builder().shipment(shipment).changedField("Priority").oldValue(shipment.getPriority().name()).newValue(request.getPriority().name()).changedBy(userId).build());
            shipment.setPriority(request.getPriority());
        }
        if (request.getStatus() != null && shipment.getStatus() != request.getStatus()) {
            auditEntryRepository.save(AuditEntry.builder().shipment(shipment).changedField("Status").oldValue(shipment.getStatus().name()).newValue(request.getStatus().name()).changedBy(userId).build());
            shipment.setStatus(request.getStatus());
        }
        
        if (request.getDeliveryLocation() != null && !request.getDeliveryLocation().isBlank()) {
            String oldDelivery = shipment.getDeliveryStops().isEmpty() ? "" : shipment.getDeliveryStops().get(0).getLocation();
            if (!oldDelivery.equals(request.getDeliveryLocation())) {
                auditEntryRepository.save(AuditEntry.builder().shipment(shipment).changedField("Delivery Location").oldValue(oldDelivery).newValue(request.getDeliveryLocation()).changedBy(userId).build());
                if (shipment.getDeliveryStops().isEmpty()) {
                    com.northhaul.entity.DeliveryStop stop = com.northhaul.entity.DeliveryStop.builder()
                        .shipment(shipment)
                        .location(request.getDeliveryLocation())
                        .sequenceOrder(1)
                        .status("pending")
                        .build();
                    shipment.getDeliveryStops().add(stop);
                } else {
                    shipment.getDeliveryStops().get(0).setLocation(request.getDeliveryLocation());
                }
            }
        }

        shipment.setSpecialInstructions(request.getSpecialInstructions());

        Shipment updated = shipmentRepository.save(shipment);
        return mapToResponse(updated);
    }

    private String generateReferenceNo() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long count = shipmentRepository.count() + 1;
        return String.format("NH-%s-%04d", dateStr, count);
    }

    public ShipmentResponse mapToResponse(Shipment shipment) {
        return ShipmentResponse.builder()
                .id(shipment.getId())
                .referenceNo(shipment.getReferenceNo())
                .clientId(shipment.getClient() != null ? shipment.getClient().getId() : null)
                .clientName(shipment.getClient() != null ? shipment.getClient().getClientName() : null)
                .pickupLocation(shipment.getPickupLocation())
                .deliveryLocations(shipment.getDeliveryStops() != null && !shipment.getDeliveryStops().isEmpty() 
                        ? shipment.getDeliveryStops().stream().map(com.northhaul.entity.DeliveryStop::getLocation).collect(Collectors.joining(", ")) 
                        : "Pending delivery")
                .goodsType(shipment.getGoodsType())
                .priority(shipment.getPriority())
                .status(shipment.getStatus())
                .assignedDriverId(shipment.getAssignedDriver() != null ? shipment.getAssignedDriver().getId() : null)
                .assignedDriverUserId(shipment.getAssignedDriver() != null && shipment.getAssignedDriver().getUser() != null ? shipment.getAssignedDriver().getUser().getId() : null)
                .assignedDriverName(shipment.getAssignedDriver() != null ? shipment.getAssignedDriver().getName() : null)
                .assignedTruckId(shipment.getAssignedTruck() != null ? shipment.getAssignedTruck().getId() : null)
                .assignedTruckReg(shipment.getAssignedTruck() != null ? shipment.getAssignedTruck().getRegistrationNo() : null)
                .createdAt(shipment.getCreatedAt())
                .updatedAt(shipment.getUpdatedAt())
                .build();
    }
}
