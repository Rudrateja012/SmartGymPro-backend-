package com.gym.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WeightLogRequest {
    @NotNull(message = "Weight is required")
    private BigDecimal weight;
}
