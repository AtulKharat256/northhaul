package com.northhaul.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateTruckRequest {
    
    @NotBlank(message = "Registration number is required")
    private String registrationNo;
    
    @NotBlank(message = "Truck type is required")
    private String type;
    
    private Double capacityTons;
    
    @NotNull(message = "Refrigeration status is required")
    private Boolean refrigeration;
}
