package com.northhaul.dto.request;

import com.northhaul.enums.Priority;
import com.northhaul.enums.ShipmentStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateShipmentRequest {

    @NotBlank(message = "Pickup location is required")
    private String pickupLocation;

    private String deliveryLocation;  // Optional

    @NotBlank(message = "Goods type is required")
    private String goodsType;

    @NotNull(message = "Priority is required")
    private Priority priority;
    
    private ShipmentStatus status;

    private String specialInstructions;
}
