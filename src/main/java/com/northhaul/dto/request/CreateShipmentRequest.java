package com.northhaul.dto.request;

import com.northhaul.enums.Priority;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateShipmentRequest {

    private Long clientId;
    
    @NotBlank
    private String pickupLocation;
    
    private String deliveryLocation;  // Optional on creation
    
    @NotBlank
    private String goodsType;
    
    private Priority priority = Priority.NORMAL;
    
    private String specialInstructions;
}
