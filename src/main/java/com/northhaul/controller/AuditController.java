package com.northhaul.controller;

import com.northhaul.entity.AuditEntry;
import com.northhaul.repository.AuditEntryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/audit")
@RequiredArgsConstructor
public class AuditController {

    private final AuditEntryRepository auditEntryRepository;

    @GetMapping("/shipments/{id}")
    public ResponseEntity<List<AuditEntry>> getShipmentAuditHistory(@PathVariable Long id) {
        List<AuditEntry> history = auditEntryRepository.findByShipmentIdOrderByChangedAtDesc(id);
        return ResponseEntity.ok(history);
    }
}
