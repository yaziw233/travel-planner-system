package com.tripplanning.entity;

import java.math.BigDecimal;

public record Poi(
        long poiId,
        String name,
        String city,
        String category,
        String address,
        BigDecimal latitude,
        BigDecimal longitude,
        String intro,
        Integer suggestedDuration,
        String status
) {
}
