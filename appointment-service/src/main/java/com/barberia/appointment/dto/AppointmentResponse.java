package com.barberia.appointment.dto;

import com.barberia.appointment.model.AppointmentStatus;
import java.time.OffsetDateTime;
import java.util.UUID;

public record AppointmentResponse(
        UUID id,
        UUID clientId,
        UUID serviceId,
        OffsetDateTime startTime,
        OffsetDateTime endTime,
        AppointmentStatus status,
        String notes,
        OffsetDateTime createdAt
) {
}
