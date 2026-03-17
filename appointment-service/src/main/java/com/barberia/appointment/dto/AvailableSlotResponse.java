package com.barberia.appointment.dto;

import java.time.OffsetDateTime;

public record AvailableSlotResponse(
        OffsetDateTime start,
        OffsetDateTime end,
        boolean available
) {
}
