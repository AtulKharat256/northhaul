package com.northhaul.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AssignDriverRequest {
    
    @NotNull(message = "Driver ID must be provided")
    private Long driverId;
    
    @NotNull(message = "Truck ID must be provided")
    private Long truckId;
    
    private String reassignmentReason; // Required if reassigning
}
