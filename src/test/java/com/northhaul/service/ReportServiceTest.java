package com.northhaul.service;

import com.northhaul.dto.response.ReportResponse;
import com.northhaul.entity.Driver;
import com.northhaul.entity.Shipment;
import com.northhaul.entity.Truck;
import com.northhaul.enums.AvailabilityStatus;
import com.northhaul.enums.ShipmentStatus;
import com.northhaul.repository.DriverRepository;
import com.northhaul.repository.ShipmentRepository;
import com.northhaul.repository.TruckRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ReportService Unit Tests")
class ReportServiceTest {

    @Mock private ShipmentRepository shipmentRepository;
    @Mock private DriverRepository driverRepository;
    @Mock private TruckRepository truckRepository;

    @InjectMocks
    private ReportService reportService;

    @Test
    @DisplayName("TC-R01: getSummaryReport returns correct totals")
    void getSummaryReport_returnsCorrectTotals() {
        Shipment delivered = Shipment.builder().id(1L).status(ShipmentStatus.DELIVERED).build();
        Shipment inTransit = Shipment.builder().id(2L).status(ShipmentStatus.IN_TRANSIT).build();
        Shipment exception = Shipment.builder().id(3L).status(ShipmentStatus.EXCEPTION).build();

        when(shipmentRepository.findAll()).thenReturn(List.of(delivered, inTransit, exception));
        when(driverRepository.findAll()).thenReturn(List.of());
        when(truckRepository.findAll()).thenReturn(List.of());

        ReportResponse report = reportService.getSummaryReport();

        assertThat(report.getTotalShipments()).isEqualTo(3);
        assertThat(report.getTotalDelivered()).isEqualTo(1);
        assertThat(report.getTotalExceptions()).isEqualTo(1);
    }

    @Test
    @DisplayName("TC-R02: getSummaryReport counts active drivers correctly")
    void getSummaryReport_countsActiveDrivers() {
        when(shipmentRepository.findAll()).thenReturn(List.of());
        when(truckRepository.findAll()).thenReturn(List.of());

        Driver available = Driver.builder().id(1L).availabilityStatus(AvailabilityStatus.AVAILABLE).build();
        Driver onTrip = Driver.builder().id(2L).availabilityStatus(AvailabilityStatus.ON_TRIP).build();
        Driver inactive = Driver.builder().id(3L).availabilityStatus(AvailabilityStatus.ON_LEAVE).build();
        when(driverRepository.findAll()).thenReturn(List.of(available, onTrip, inactive));

        ReportResponse report = reportService.getSummaryReport();

        assertThat(report.getActiveDrivers()).isEqualTo(2);
    }

    @Test
    @DisplayName("TC-R03: getSummaryReport counts available trucks correctly")
    void getSummaryReport_countsAvailableTrucks() {
        when(shipmentRepository.findAll()).thenReturn(List.of());
        when(driverRepository.findAll()).thenReturn(List.of());

        Truck available = Truck.builder().id(1L).availabilityStatus(AvailabilityStatus.AVAILABLE).build();
        Truck inUse = Truck.builder().id(2L).availabilityStatus(AvailabilityStatus.IN_USE).build();
        when(truckRepository.findAll()).thenReturn(List.of(available, inUse));

        ReportResponse report = reportService.getSummaryReport();

        assertThat(report.getAvailableTrucks()).isEqualTo(1);
    }

    @Test
    @DisplayName("TC-R04: getSummaryReport groups shipmentsByStatus correctly")
    void getSummaryReport_groupsByStatus() {
        Shipment s1 = Shipment.builder().id(1L).status(ShipmentStatus.DELIVERED).build();
        Shipment s2 = Shipment.builder().id(2L).status(ShipmentStatus.DELIVERED).build();
        Shipment s3 = Shipment.builder().id(3L).status(ShipmentStatus.IN_TRANSIT).build();

        when(shipmentRepository.findAll()).thenReturn(List.of(s1, s2, s3));
        when(driverRepository.findAll()).thenReturn(List.of());
        when(truckRepository.findAll()).thenReturn(List.of());

        ReportResponse report = reportService.getSummaryReport();

        assertThat(report.getShipmentsByStatus()).containsEntry("DELIVERED", 2L);
        assertThat(report.getShipmentsByStatus()).containsEntry("IN_TRANSIT", 1L);
    }

    @Test
    @DisplayName("TC-R05: getSummaryReport with empty database returns zeroes")
    void getSummaryReport_emptyDatabase_returnsZeroes() {
        when(shipmentRepository.findAll()).thenReturn(List.of());
        when(driverRepository.findAll()).thenReturn(List.of());
        when(truckRepository.findAll()).thenReturn(List.of());

        ReportResponse report = reportService.getSummaryReport();

        assertThat(report.getTotalShipments()).isZero();
        assertThat(report.getTotalDelivered()).isZero();
        assertThat(report.getActiveDrivers()).isZero();
        assertThat(report.getAvailableTrucks()).isZero();
        assertThat(report.getShipmentsByStatus()).isEmpty();
    }
}
