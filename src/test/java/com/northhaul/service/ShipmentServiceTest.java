package com.northhaul.service;

import com.northhaul.dto.request.CreateShipmentRequest;
import com.northhaul.dto.response.ShipmentResponse;
import com.northhaul.entity.Client;
import com.northhaul.entity.DeliveryStop;
import com.northhaul.entity.Shipment;
import com.northhaul.enums.Priority;
import com.northhaul.enums.ShipmentStatus;
import com.northhaul.repository.AuditEntryRepository;
import com.northhaul.repository.ClientRepository;
import com.northhaul.repository.ShipmentRepository;
import com.northhaul.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ShipmentService Unit Tests")
class ShipmentServiceTest {

    @Mock
    private ShipmentRepository shipmentRepository;

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private AuditEntryRepository auditEntryRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ShipmentService shipmentService;

    private Shipment sampleShipment;

    @BeforeEach
    void setUp() {
        sampleShipment = Shipment.builder()
                .id(1L)
                .referenceNo("NH-20260426-0001")
                .pickupLocation("Delhi Warehouse")
                .goodsType("Electronics")
                .priority(Priority.NORMAL)
                .status(ShipmentStatus.CREATED)
                .deliveryStops(new ArrayList<>())
                .statusEvents(new ArrayList<>())
                .auditEntries(new ArrayList<>())
                .build();
    }

    // ───────────────────── CREATE SHIPMENT ─────────────────────

    @Test
    @DisplayName("TC-S01: createShipment - success without client")
    void createShipment_withNoClient_shouldReturnResponse() {
        CreateShipmentRequest request = new CreateShipmentRequest();
        request.setPickupLocation("Delhi Warehouse");
        request.setGoodsType("Electronics");
        request.setPriority(Priority.NORMAL);

        when(shipmentRepository.count()).thenReturn(0L);
        when(shipmentRepository.save(any(Shipment.class))).thenReturn(sampleShipment);

        ShipmentResponse response = shipmentService.createShipment(request);

        assertThat(response).isNotNull();
        assertThat(response.getPickupLocation()).isEqualTo("Delhi Warehouse");
        assertThat(response.getStatus()).isEqualTo(ShipmentStatus.CREATED);
        verify(shipmentRepository, times(1)).save(any(Shipment.class));
    }

    @Test
    @DisplayName("TC-S02: createShipment - with delivery location should add a DeliveryStop")
    void createShipment_withDeliveryLocation_shouldAddStop() {
        CreateShipmentRequest request = new CreateShipmentRequest();
        request.setPickupLocation("Delhi Warehouse");
        request.setGoodsType("Furniture");
        request.setPriority(Priority.HIGH);
        request.setDeliveryLocation("Mumbai Port");

        Shipment shipmentWithStop = Shipment.builder()
                .id(2L)
                .referenceNo("NH-20260426-0002")
                .pickupLocation("Delhi Warehouse")
                .goodsType("Furniture")
                .priority(Priority.HIGH)
                .status(ShipmentStatus.CREATED)
                .deliveryStops(List.of(
                        DeliveryStop.builder().location("Mumbai Port").sequenceOrder(1).status("pending").build()
                ))
                .statusEvents(new ArrayList<>())
                .auditEntries(new ArrayList<>())
                .build();

        when(shipmentRepository.count()).thenReturn(1L);
        when(shipmentRepository.save(any(Shipment.class))).thenReturn(shipmentWithStop);

        ShipmentResponse response = shipmentService.createShipment(request);

        assertThat(response.getDeliveryLocations()).contains("Mumbai Port");
    }

    @Test
    @DisplayName("TC-S03: createShipment - with invalid clientId should throw exception")
    void createShipment_withInvalidClientId_shouldThrow() {
        CreateShipmentRequest request = new CreateShipmentRequest();
        request.setClientId(99L);
        request.setPickupLocation("Chennai");
        request.setGoodsType("Chemicals");

        when(clientRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> shipmentService.createShipment(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Client not found");
    }

    // ───────────────────── GET ALL SHIPMENTS ─────────────────────

    @Test
    @DisplayName("TC-S04: getAllShipments - should return list of responses")
    void getAllShipments_shouldReturnList() {
        Shipment second = Shipment.builder()
                .id(2L).referenceNo("NH-0002").pickupLocation("Pune").goodsType("Food")
                .priority(Priority.LOW).status(ShipmentStatus.ASSIGNED)
                .deliveryStops(new ArrayList<>()).statusEvents(new ArrayList<>()).auditEntries(new ArrayList<>())
                .build();

        when(shipmentRepository.findAll()).thenReturn(List.of(sampleShipment, second));

        List<ShipmentResponse> result = shipmentService.getAllShipments();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getReferenceNo()).isEqualTo("NH-20260426-0001");
    }

    @Test
    @DisplayName("TC-S05: getAllShipments - empty database returns empty list")
    void getAllShipments_emptyDatabase_returnsEmpty() {
        when(shipmentRepository.findAll()).thenReturn(List.of());

        List<ShipmentResponse> result = shipmentService.getAllShipments();

        assertThat(result).isEmpty();
    }

    // ───────────────────── GET SHIPMENT BY ID ─────────────────────

    @Test
    @DisplayName("TC-S06: getShipmentById - found returns correct shipment")
    void getShipmentById_found_returnsShipment() {
        when(shipmentRepository.findById(1L)).thenReturn(Optional.of(sampleShipment));

        ShipmentResponse response = shipmentService.getShipmentById(1L);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getGoodsType()).isEqualTo("Electronics");
    }

    @Test
    @DisplayName("TC-S07: getShipmentById - not found throws EntityNotFoundException")
    void getShipmentById_notFound_throwsException() {
        when(shipmentRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> shipmentService.getShipmentById(999L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Shipment not found");
    }

    // ───────────────────── REFERENCE NUMBER ─────────────────────

    @Test
    @DisplayName("TC-S08: createShipment - generated reference number follows NH-YYYYMMDD-XXXX format")
    void createShipment_referenceNoFormatIsCorrect() {
        CreateShipmentRequest request = new CreateShipmentRequest();
        request.setPickupLocation("Kolkata");
        request.setGoodsType("Machinery");

        when(shipmentRepository.count()).thenReturn(4L);
        when(shipmentRepository.save(any(Shipment.class))).thenAnswer(invocation -> {
            Shipment s = invocation.getArgument(0);
            s.setId(5L);
            // deliveryStops is already initialized via @Builder.Default
            return s;
        });

        ShipmentResponse response = shipmentService.createShipment(request);

        assertThat(response).isNotNull();
        // Verify save was called with a shipment whose referenceNo matches the pattern
        verify(shipmentRepository).save(argThat(s ->
                s.getReferenceNo() != null && s.getReferenceNo().matches("NH-\\d{8}-\\d{4}")
        ));
    }
}
