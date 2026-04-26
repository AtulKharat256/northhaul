package com.northhaul.service;

import com.northhaul.entity.AuditEntry;
import com.northhaul.entity.Shipment;
import com.northhaul.repository.AuditEntryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditEntryRepository auditEntryRepository;

    @Transactional
    public void logChange(Shipment shipment, String field, String oldValue, String newValue, Long userId) {
        // Only log if something actually changed
        if (oldValue == null && newValue == null) return;
        if (oldValue != null && oldValue.equals(newValue)) return;

        AuditEntry entry = AuditEntry.builder()
                .shipment(shipment)
                .changedField(field)
                .oldValue(oldValue)
                .newValue(newValue)
                .changedBy(userId) // Will be real user ID once security is added
                .build();

        auditEntryRepository.save(entry);
    }

    public List<AuditEntry> getShipmentAuditHistory(Long shipmentId) {
        return auditEntryRepository.findByShipmentIdOrderByChangedAtDesc(shipmentId);
    }
}
