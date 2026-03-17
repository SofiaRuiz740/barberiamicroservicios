package com.barberia.client.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ClientUpsertRequest(
        @NotBlank String name,
        @Email @NotBlank String email,
        @NotBlank String phone
) {
}
