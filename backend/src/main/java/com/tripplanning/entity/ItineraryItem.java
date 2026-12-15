package com.tripplanning.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public record ItineraryItem(
        long itemId,
        long tripId,
        LocalDate activityDate,
        @JsonFormat(pattern = "HH:mm") LocalTime startTime,
        @JsonFormat(pattern = "HH:mm") LocalTime endTime,
        String name,
        String activityType,
        Long poiId,
        String locationName,
        String locationAddress,
        String notes,
        int version,
        BigDecimal latitude,
        BigDecimal longitude
) {
}
