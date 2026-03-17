package com.barberia.appointment.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record BarberServiceUpsertRequest(
        @NotBlank String name,
        @NotBlank String description,
        @NotNull @Min(10) Integer durationMinutes,
        @NotNull @DecimalMin("0.0") BigDecimal price
) {
}
