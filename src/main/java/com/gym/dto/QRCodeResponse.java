package com.gym.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class QRCodeResponse {
    private String userId;
    private String token;
    private Long timestamp;
    private Long expiresAt;
}
