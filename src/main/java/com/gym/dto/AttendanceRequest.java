package com.gym.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AttendanceRequest {
    @NotNull(message = "Client ID is required")
    private Long clientId;
    
    @NotNull(message = "Trainer ID is required")
    private Long trainerId;
    
    @NotNull(message = "QR Token is required")
    private String qrToken;
    
    private Long timestamp;
}
