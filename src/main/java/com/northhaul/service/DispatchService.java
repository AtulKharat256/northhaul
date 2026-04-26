package com.northhaul.service;

import com.northhaul.dto.request.AssignDriverRequest;
import com.northhaul.dto.response.ShipmentResponse;
import com.northhaul.entity.Driver;
import com.northhaul.entity.Shipment;
import com.northhaul.entity.Truck;
import com.northhaul.enums.AvailabilityStatus;
import com.northhaul.enums.ShipmentStatus;
import com.northhaul.repository.DriverRepository;
import com.northhaul.repository.ShipmentRepository;
import com.northhaul.repository.TruckRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DispatchService {

    private final ShipmentRepository shipmentRepository;
    private final DriverRepository driverRepository;
    private final TruckRepository truckRepository;
    private final ShipmentService shipmentService;

    public List<Driver> getAvailableDrivers() {
        return driverRepository.findByAvailabilityStatus(AvailabilityStatus.AVAILABLE);
    }

    public List<Truck> getAvailableTrucks() {
        return truckRepository.findByAvailabilityStatus(AvailabilityStatus.AVAILABLE);
    }

    @Transactional
    public ShipmentResponse assignDriverAndTruck(Long shipmentId, AssignDriverRequest request) {
        Shipment shipment = shipmentRepository.findById(shipmentId)
                .orElseThrow(() -> new RuntimeException("Shipment not found"));

        Driver driver = driverRepository.findById(request.getDriverId())
                .orElseThrow(() -> new RuntimeException("Driver not found"));

        Truck truck = truckRepository.findById(request.getTruckId())
                .orElseThrow(() -> new RuntimeException("Truck not found"));

        // If replacing an existing driver/truck, free them up
        if (shipment.getAssignedDriver() != null && !shipment.getAssignedDriver().getId().equals(driver.getId())) {
            Driver oldDriver = shipment.getAssignedDriver();
            oldDriver.setAvailabilityStatus(AvailabilityStatus.AVAILABLE);
            driverRepository.save(oldDriver);
        }

        if (shipment.getAssignedTruck() != null && !shipment.getAssignedTruck().getId().equals(truck.getId())) {
            Truck oldTruck = shipment.getAssignedTruck();
            oldTruck.setAvailabilityStatus(AvailabilityStatus.AVAILABLE);
            truckRepository.save(oldTruck);
        }

        // Update new driver and truck status
        driver.setAvailabilityStatus(AvailabilityStatus.ON_TRIP);
        truck.setAvailabilityStatus(AvailabilityStatus.IN_USE);
        driverRepository.save(driver);
        truckRepository.save(truck);

        // Update shipment
        shipment.setAssignedDriver(driver);
        shipment.setAssignedTruck(truck);
        
        // Update status if it was just CREATED
        if (shipment.getStatus() == ShipmentStatus.CREATED) {
            shipment.setStatus(ShipmentStatus.ASSIGNED);
        }

        Shipment savedShipment = shipmentRepository.save(shipment);
        return shipmentService.mapToResponse(savedShipment);
    }
}
