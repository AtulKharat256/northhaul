package com.northhaul.service;

import com.northhaul.entity.AuditEntry;
import com.northhaul.entity.Shipment;
import com.northhaul.repository.AuditEntryRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuditService Unit Tests")
class AuditServiceTest {

    @Mock
    private AuditEntryRepository auditEntryRepository;

    @InjectMocks
    private AuditService auditService;

    @Test
    @DisplayName("TC-AU01: logChange saves entry when values differ")
    void logChange_savesWhenValuesDiffer() {
        Shipment shipment = Shipment.builder().id(1L).build();
        
        auditService.logChange(shipment, "status", "CREATED", "ASSIGNED", 100L);

        verify(auditEntryRepository, times(1)).save(any(AuditEntry.class));
    }

    @Test
    @DisplayName("TC-AU02: logChange does not save when values are same")
    void logChange_doesNotSaveWhenValuesAreSame() {
        Shipment shipment = Shipment.builder().id(1L).build();
        
        auditService.logChange(shipment, "status", "CREATED", "CREATED", 100L);

        verify(auditEntryRepository, never()).save(any(AuditEntry.class));
    }

    @Test
    @DisplayName("TC-AU03: logChange does not save when both values are null")
    void logChange_doesNotSaveWhenBothValuesAreNull() {
        Shipment shipment = Shipment.builder().id(1L).build();
        
        auditService.logChange(shipment, "notes", null, null, 100L);

        verify(auditEntryRepository, never()).save(any(AuditEntry.class));
    }

    @Test
    @DisplayName("TC-AU04: getShipmentAuditHistory returns history")
    void getShipmentAuditHistory_returnsList() {
        AuditEntry entry = AuditEntry.builder().id(1L).changedField("status").build();
        when(auditEntryRepository.findByShipmentIdOrderByChangedAtDesc(1L)).thenReturn(List.of(entry));

        List<AuditEntry> result = auditService.getShipmentAuditHistory(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getChangedField()).isEqualTo("status");
    }
}
