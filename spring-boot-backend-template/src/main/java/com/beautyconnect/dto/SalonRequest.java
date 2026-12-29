package com.beautyconnect.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record SalonRequest(
        @NotBlank(message = "Salon name is required")
        String name,

        @NotBlank(message = "Address is required")
        String address,

        @NotNull(message = "Latitude is required")
        BigDecimal latitude,

        @NotNull(message = "Longitude is required")
        BigDecimal longitude,

        String phone,

        @NotBlank(message = "Operating hours are required")
        String operatingHours
) {}
