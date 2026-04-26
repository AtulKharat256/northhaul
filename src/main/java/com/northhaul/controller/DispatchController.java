package com.northhaul.controller;

import com.northhaul.dto.request.AssignDriverRequest;
import com.northhaul.dto.response.ShipmentResponse;
import com.northhaul.entity.Driver;
import com.northhaul.entity.Truck;
import com.northhaul.service.DispatchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/dispatch")
@RequiredArgsConstructor
public class DispatchController {

    private final DispatchService dispatchService;

    @GetMapping("/drivers/available")
    public ResponseEntity<List<Driver>> getAvailableDrivers() {
        return ResponseEntity.ok(dispatchService.getAvailableDrivers());
    }

    @GetMapping("/trucks/available")
    public ResponseEntity<List<Truck>> getAvailableTrucks() {
        return ResponseEntity.ok(dispatchService.getAvailableTrucks());
    }

    @PostMapping("/shipments/{shipmentId}/assign")
    public ResponseEntity<ShipmentResponse> assignDriverAndTruck(
            @PathVariable Long shipmentId,
            @Valid @RequestBody AssignDriverRequest request) {
        return ResponseEntity.ok(dispatchService.assignDriverAndTruck(shipmentId, request));
    }
    
    @PutMapping("/shipments/{shipmentId}/reassign")
    public ResponseEntity<ShipmentResponse> reassignDriverAndTruck(
            @PathVariable Long shipmentId,
            @Valid @RequestBody AssignDriverRequest request) {
        if (request.getReassignmentReason() == null || request.getReassignmentReason().trim().isEmpty()) {
            throw new IllegalArgumentException("Reassignment reason is required");
        }
        return ResponseEntity.ok(dispatchService.assignDriverAndTruck(shipmentId, request));
    }
}
