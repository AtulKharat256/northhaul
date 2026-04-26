package com.northhaul.dto.response;

import com.northhaul.enums.Priority;
import com.northhaul.enums.ShipmentStatus;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ShipmentResponse {
    private Long id;
    private String referenceNo;
    private Long clientId;
    private String clientName;
    private String pickupLocation;
    private String deliveryLocations;
    private String goodsType;
    private Priority priority;
    private ShipmentStatus status;
    private Long assignedDriverId;
    private Long assignedDriverUserId;
    private String assignedDriverName;
    private Long assignedTruckId;
    private String assignedTruckReg;
    private LocalDateTime expectedPickup;
    private LocalDateTime expectedDelivery;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
