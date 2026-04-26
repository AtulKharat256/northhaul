package com.northhaul.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateDriverRequest {
    
    @NotBlank(message = "Name is required")
    private String name;
    
    @NotBlank(message = "Phone is required")
    private String phone;
    
    private String experienceLevel;
    
    @NotBlank(message = "Email is required")
    @Email(message = "Must be a valid email format")
    private String email;
    
    @NotBlank(message = "Password is required")
    private String password;
}
