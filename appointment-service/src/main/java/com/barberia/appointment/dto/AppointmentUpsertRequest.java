package com.barberia.appointment.dto;

import com.barberia.appointment.model.AppointmentStatus;
import jakarta.validation.constraints.NotNull;
import java.time.OffsetDateTime;
import java.util.UUID;

public record AppointmentUpsertRequest(
        @NotNull UUID clientId,
        @NotNull UUID serviceId,
        @NotNull OffsetDateTime startTime,
        OffsetDateTime endTime,
        AppointmentStatus status,
        String notes
) {
}
