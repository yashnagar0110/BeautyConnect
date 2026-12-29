package com.beautyconnect.dto;

import java.math.BigDecimal;

public record SalonResponse(
        Long id,
        Long providerId,
        String name,
        String address,
        BigDecimal latitude,
        BigDecimal longitude,
        String phone,
        String operatingHours,
        BigDecimal rating
) {}
