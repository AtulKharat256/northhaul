package com.northhaul.service;

import com.northhaul.dto.request.UpdateStatusRequest;
import com.northhaul.dto.response.ShipmentResponse;
import com.northhaul.entity.Driver;
import com.northhaul.entity.Shipment;
import com.northhaul.entity.StatusEvent;
import com.northhaul.entity.Truck;
import com.northhaul.enums.AvailabilityStatus;
import com.northhaul.enums.Priority;
import com.northhaul.enums.ShipmentStatus;
import com.northhaul.repository.DriverRepository;
import com.northhaul.repository.ShipmentRepository;
import com.northhaul.repository.StatusEventRepository;
import com.northhaul.repository.TruckRepository;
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
@DisplayName("TrackingService Unit Tests")
class TrackingServiceTest {

    @Mock private ShipmentRepository shipmentRepository;
    @Mock private StatusEventRepository statusEventRepository;
    @Mock private AuditService auditService;
    @Mock private ShipmentService shipmentService;
    @Mock private DriverRepository driverRepository;
    @Mock private TruckRepository truckRepository;

    @InjectMocks
    private TrackingService trackingService;

    private Shipment shipment;

    @BeforeEach
    void setUp() {
        shipment = Shipment.builder()
                .id(1L).referenceNo("NH-0001")
                .pickupLocation("Delhi").goodsType("Goods")
                .priority(Priority.NORMAL)
                .status(ShipmentStatus.ASSIGNED)
                .deliveryStops(new ArrayList<>())
                .statusEvents(new ArrayList<>())
                .auditEntries(new ArrayList<>())
                .build();
    }

    @Test
    @DisplayName("TC-T01: updateStatus changes status and saves event")
    void updateStatus_changesStatusAndSavesEvent() {
        UpdateStatusRequest request = new UpdateStatusRequest();
        request.setStatus(ShipmentStatus.IN_TRANSIT);
        request.setLocation("Agra");
        request.setNotes("On the way");

        when(shipmentRepository.findById(1L)).thenReturn(Optional.of(shipment));
        when(shipmentRepository.save(any())).thenReturn(shipment);
        when(shipmentService.mapToResponse(any())).thenReturn(
                ShipmentResponse.builder().id(1L).status(ShipmentStatus.IN_TRANSIT).build());

        ShipmentResponse response = trackingService.updateStatus(1L, request);

        assertThat(response.getStatus()).isEqualTo(ShipmentStatus.IN_TRANSIT);
        verify(statusEventRepository).save(any(StatusEvent.class));
    }

    @Test
    @DisplayName("TC-T02: updateStatus frees driver and truck on DELIVERED")
    void updateStatus_delivered_freesDriverAndTruck() {
        Driver driver = Driver.builder().id(5L).availabilityStatus(AvailabilityStatus.ON_TRIP).build();
        Truck truck = Truck.builder().id(6L).availabilityStatus(AvailabilityStatus.IN_USE).build();
        shipment.setAssignedDriver(driver);
        shipment.setAssignedTruck(truck);

        UpdateStatusRequest request = new UpdateStatusRequest();
        request.setStatus(ShipmentStatus.DELIVERED);

        when(shipmentRepository.findById(1L)).thenReturn(Optional.of(shipment));
        when(shipmentRepository.save(any())).thenReturn(shipment);
        when(shipmentService.mapToResponse(any())).thenReturn(
                ShipmentResponse.builder().id(1L).status(ShipmentStatus.DELIVERED).build());

        trackingService.updateStatus(1L, request);

        verify(driverRepository).save(argThat(d -> d.getAvailabilityStatus() == AvailabilityStatus.AVAILABLE));
        verify(truckRepository).save(argThat(t -> t.getAvailabilityStatus() == AvailabilityStatus.AVAILABLE));
    }

    @Test
    @DisplayName("TC-T03: updateStatus throws if shipment not found")
    void updateStatus_shipmentNotFound_throwsException() {
        UpdateStatusRequest request = new UpdateStatusRequest();
        request.setStatus(ShipmentStatus.IN_TRANSIT);

        when(shipmentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> trackingService.updateStatus(99L, request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Shipment not found");
    }

    @Test
    @DisplayName("TC-T04: updateStatus throws if already DELIVERED")
    void updateStatus_alreadyDelivered_throwsException() {
        shipment.setStatus(ShipmentStatus.DELIVERED);
        UpdateStatusRequest request = new UpdateStatusRequest();
        request.setStatus(ShipmentStatus.IN_TRANSIT);

        when(shipmentRepository.findById(1L)).thenReturn(Optional.of(shipment));

        assertThatThrownBy(() -> trackingService.updateStatus(1L, request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Cannot update status of a delivered shipment");
    }

    @Test
    @DisplayName("TC-T05: getShipmentTimeline returns ordered events")
    void getShipmentTimeline_returnsOrderedEvents() {
        StatusEvent e1 = StatusEvent.builder().id(1L).status(ShipmentStatus.ASSIGNED).build();
        StatusEvent e2 = StatusEvent.builder().id(2L).status(ShipmentStatus.IN_TRANSIT).build();
        when(statusEventRepository.findByShipmentIdOrderByTimestampAsc(1L)).thenReturn(List.of(e1, e2));

        List<StatusEvent> result = trackingService.getShipmentTimeline(1L);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getStatus()).isEqualTo(ShipmentStatus.ASSIGNED);
        assertThat(result.get(1).getStatus()).isEqualTo(ShipmentStatus.IN_TRANSIT);
    }
}
