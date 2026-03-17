package com.barberia.auth.dto;

import com.barberia.auth.model.UserRole;
import java.time.OffsetDateTime;
import java.util.UUID;

public record UserProfileResponse(
        UUID id,
        String name,
        String email,
        UserRole role,
        OffsetDateTime createdAt
) {
}
