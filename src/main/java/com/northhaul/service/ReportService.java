package com.northhaul.service;

import com.northhaul.dto.response.ReportResponse;
import com.northhaul.entity.Shipment;
import com.northhaul.enums.AvailabilityStatus;
import com.northhaul.enums.ShipmentStatus;
import com.northhaul.repository.DriverRepository;
import com.northhaul.repository.ShipmentRepository;
import com.northhaul.repository.TruckRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final ShipmentRepository shipmentRepository;
    private final DriverRepository driverRepository;
    private final TruckRepository truckRepository;

    public ReportResponse getSummaryReport() {
        List<Shipment> allShipments = shipmentRepository.findAll();
        
        long totalDelivered = allShipments.stream().filter(s -> s.getStatus() == ShipmentStatus.DELIVERED).count();
        long totalExceptions = allShipments.stream().filter(s -> s.getStatus() == ShipmentStatus.EXCEPTION).count();
        
        Map<String, Long> statusCounts = allShipments.stream()
                .collect(Collectors.groupingBy(s -> s.getStatus().name(), Collectors.counting()));
                
        long activeDrivers = driverRepository.findAll().stream().filter(d -> d.getAvailabilityStatus() == AvailabilityStatus.AVAILABLE || d.getAvailabilityStatus() == AvailabilityStatus.ON_TRIP).count();
        long availableTrucks = truckRepository.findAll().stream().filter(t -> t.getAvailabilityStatus() == AvailabilityStatus.AVAILABLE).count();

        return ReportResponse.builder()
                .totalShipments(allShipments.size())
                .totalDelivered(totalDelivered)
                .totalExceptions(totalExceptions)
                .activeDrivers(activeDrivers)
                .availableTrucks(availableTrucks)
                .shipmentsByStatus(statusCounts)
                .build();
    }
}
