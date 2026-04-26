package com.northhaul.service;

import com.northhaul.dto.request.AssignDriverRequest;
import com.northhaul.dto.response.ShipmentResponse;
import com.northhaul.entity.Driver;
import com.northhaul.entity.Shipment;
import com.northhaul.entity.Truck;
import com.northhaul.enums.AvailabilityStatus;
import com.northhaul.enums.Priority;
import com.northhaul.enums.ShipmentStatus;
import com.northhaul.repository.DriverRepository;
import com.northhaul.repository.ShipmentRepository;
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
@DisplayName("DispatchService Unit Tests")
class DispatchServiceTest {

    @Mock
    private ShipmentRepository shipmentRepository;

    @Mock
    private DriverRepository driverRepository;

    @Mock
    private TruckRepository truckRepository;

    @Mock
    private ShipmentService shipmentService;

    @InjectMocks
    private DispatchService dispatchService;

    private Driver availableDriver;
    private Truck availableTruck;
    private Shipment createdShipment;

    @BeforeEach
    void setUp() {
        availableDriver = Driver.builder()
                .id(10L)
                .name("Rajan Kumar")
                .phone("9876543210")
                .availabilityStatus(AvailabilityStatus.AVAILABLE)
                .build();

        availableTruck = Truck.builder()
                .id(20L)
                .registrationNo("DL-01-AB-1234")
                .type("container")
                .capacityTons(10.0)
                .availabilityStatus(AvailabilityStatus.AVAILABLE)
                .build();

        createdShipment = Shipment.builder()
                .id(1L)
                .referenceNo("NH-20260426-0001")
                .pickupLocation("Delhi")
                .goodsType("Electronics")
                .priority(Priority.NORMAL)
                .status(ShipmentStatus.CREATED)
                .deliveryStops(new ArrayList<>())
                .statusEvents(new ArrayList<>())
                .auditEntries(new ArrayList<>())
                .build();
    }

    // ───────────────────── GET AVAILABLE DRIVERS/TRUCKS ─────────────────────

    @Test
    @DisplayName("TC-D01: getAvailableDrivers - returns only AVAILABLE drivers")
    void getAvailableDrivers_returnsOnlyAvailableDrivers() {
        when(driverRepository.findByAvailabilityStatus(AvailabilityStatus.AVAILABLE))
                .thenReturn(List.of(availableDriver));

        List<Driver> result = dispatchService.getAvailableDrivers();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getAvailabilityStatus()).isEqualTo(AvailabilityStatus.AVAILABLE);
    }

    @Test
    @DisplayName("TC-D02: getAvailableTrucks - returns only AVAILABLE trucks")
    void getAvailableTrucks_returnsOnlyAvailableTrucks() {
        when(truckRepository.findByAvailabilityStatus(AvailabilityStatus.AVAILABLE))
                .thenReturn(List.of(availableTruck));

        List<Truck> result = dispatchService.getAvailableTrucks();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getRegistrationNo()).isEqualTo("DL-01-AB-1234");
    }

    // ───────────────────── ASSIGN DRIVER AND TRUCK ─────────────────────

    @Test
    @DisplayName("TC-D03: assignDriverAndTruck - success changes statuses to ON_TRIP / IN_USE and ASSIGNED")
    void assignDriverAndTruck_success_updatesStatuses() {
        AssignDriverRequest request = new AssignDriverRequest();
        request.setDriverId(10L);
        request.setTruckId(20L);

        Shipment savedShipment = Shipment.builder()
                .id(1L).referenceNo("NH-20260426-0001").pickupLocation("Delhi")
                .goodsType("Electronics").priority(Priority.NORMAL).status(ShipmentStatus.ASSIGNED)
                .assignedDriver(availableDriver).assignedTruck(availableTruck)
                .deliveryStops(new ArrayList<>()).statusEvents(new ArrayList<>()).auditEntries(new ArrayList<>())
                .build();

        when(shipmentRepository.findById(1L)).thenReturn(Optional.of(createdShipment));
        when(driverRepository.findById(10L)).thenReturn(Optional.of(availableDriver));
        when(truckRepository.findById(20L)).thenReturn(Optional.of(availableTruck));
        when(shipmentRepository.save(any(Shipment.class))).thenReturn(savedShipment);
        when(shipmentService.mapToResponse(any(Shipment.class))).thenReturn(
                ShipmentResponse.builder().id(1L).status(ShipmentStatus.ASSIGNED).build()
        );

        ShipmentResponse response = dispatchService.assignDriverAndTruck(1L, request);

        assertThat(response.getStatus()).isEqualTo(ShipmentStatus.ASSIGNED);

        // Verify driver/truck availability was updated
        verify(driverRepository).save(argThat(d -> d.getAvailabilityStatus() == AvailabilityStatus.ON_TRIP));
        verify(truckRepository).save(argThat(t -> t.getAvailabilityStatus() == AvailabilityStatus.IN_USE));
    }

    @Test
    @DisplayName("TC-D04: assignDriverAndTruck - shipment not found throws RuntimeException")
    void assignDriverAndTruck_shipmentNotFound_throwsException() {
        AssignDriverRequest request = new AssignDriverRequest();
        request.setDriverId(10L);
        request.setTruckId(20L);

        when(shipmentRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> dispatchService.assignDriverAndTruck(999L, request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Shipment not found");
    }

    @Test
    @DisplayName("TC-D05: assignDriverAndTruck - driver not found throws RuntimeException")
    void assignDriverAndTruck_driverNotFound_throwsException() {
        AssignDriverRequest request = new AssignDriverRequest();
        request.setDriverId(999L);
        request.setTruckId(20L);

        when(shipmentRepository.findById(1L)).thenReturn(Optional.of(createdShipment));
        when(driverRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> dispatchService.assignDriverAndTruck(1L, request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Driver not found");
    }

    @Test
    @DisplayName("TC-D06: assignDriverAndTruck - truck not found throws RuntimeException")
    void assignDriverAndTruck_truckNotFound_throwsException() {
        AssignDriverRequest request = new AssignDriverRequest();
        request.setDriverId(10L);
        request.setTruckId(999L);

        when(shipmentRepository.findById(1L)).thenReturn(Optional.of(createdShipment));
        when(driverRepository.findById(10L)).thenReturn(Optional.of(availableDriver));
        when(truckRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> dispatchService.assignDriverAndTruck(1L, request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Truck not found");
    }

    @Test
    @DisplayName("TC-D07: assignDriverAndTruck - reassignment frees old driver and truck")
    void assignDriverAndTruck_reassignment_freesOldDriverAndTruck() {
        Driver oldDriver = Driver.builder()
                .id(5L).name("Old Driver").availabilityStatus(AvailabilityStatus.ON_TRIP).build();
        Truck oldTruck = Truck.builder()
                .id(6L).registrationNo("HR-01-ZZ-9999").type("flatbed")
                .availabilityStatus(AvailabilityStatus.IN_USE).build();

        Shipment assignedShipment = Shipment.builder()
                .id(1L).referenceNo("NH-0001").pickupLocation("Delhi").goodsType("Goods")
                .priority(Priority.NORMAL).status(ShipmentStatus.ASSIGNED)
                .assignedDriver(oldDriver).assignedTruck(oldTruck)
                .deliveryStops(new ArrayList<>()).statusEvents(new ArrayList<>()).auditEntries(new ArrayList<>())
                .build();

        AssignDriverRequest request = new AssignDriverRequest();
        request.setDriverId(10L);  // new driver
        request.setTruckId(20L);   // new truck

        when(shipmentRepository.findById(1L)).thenReturn(Optional.of(assignedShipment));
        when(driverRepository.findById(10L)).thenReturn(Optional.of(availableDriver));
        when(truckRepository.findById(20L)).thenReturn(Optional.of(availableTruck));
        when(shipmentRepository.save(any())).thenReturn(assignedShipment);
        when(shipmentService.mapToResponse(any())).thenReturn(ShipmentResponse.builder().id(1L).status(ShipmentStatus.ASSIGNED).build());

        dispatchService.assignDriverAndTruck(1L, request);

        // Old driver and truck should be freed
        verify(driverRepository).save(argThat(d -> d.getId().equals(5L) && d.getAvailabilityStatus() == AvailabilityStatus.AVAILABLE));
        verify(truckRepository).save(argThat(t -> t.getId().equals(6L) && t.getAvailabilityStatus() == AvailabilityStatus.AVAILABLE));
    }
}
