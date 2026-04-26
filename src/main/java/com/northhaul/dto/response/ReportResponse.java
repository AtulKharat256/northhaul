package com.northhaul.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReportResponse {
    private long totalShipments;
    private long totalDelivered;
    private long totalExceptions;
    private long activeDrivers;
    private long availableTrucks;
    private Map<String, Long> shipmentsByStatus;
}
