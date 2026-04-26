package com.northhaul.controller;

import com.northhaul.dto.request.UpdateStatusRequest;
import com.northhaul.dto.response.ShipmentResponse;
import com.northhaul.entity.AuditEntry;
import com.northhaul.entity.StatusEvent;
import com.northhaul.service.AuditService;
import com.northhaul.service.TrackingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tracking")
@RequiredArgsConstructor
public class TrackingController {

    private final TrackingService trackingService;
    private final AuditService auditService;

    @PostMapping("/shipments/{shipmentId}/status")
    public ResponseEntity<ShipmentResponse> updateStatus(
            @PathVariable Long shipmentId,
            @Valid @RequestBody UpdateStatusRequest request) {
        return ResponseEntity.ok(trackingService.updateStatus(shipmentId, request));
    }

    @GetMapping("/shipments/{shipmentId}/timeline")
    public ResponseEntity<List<StatusEvent>> getShipmentTimeline(@PathVariable Long shipmentId) {
        return ResponseEntity.ok(trackingService.getShipmentTimeline(shipmentId));
    }

    @GetMapping("/shipments/{shipmentId}/audit")
    public ResponseEntity<List<AuditEntry>> getShipmentAuditHistory(@PathVariable Long shipmentId) {
        return ResponseEntity.ok(auditService.getShipmentAuditHistory(shipmentId));
    }
}
