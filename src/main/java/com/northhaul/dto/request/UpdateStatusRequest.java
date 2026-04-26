package com.northhaul.dto.request;

import com.northhaul.enums.ShipmentStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateStatusRequest {
    
    @NotNull(message = "New status must be provided")
    private ShipmentStatus status;
    
    private String location;
    private String notes;
}
