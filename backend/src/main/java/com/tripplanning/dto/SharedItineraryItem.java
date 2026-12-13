package com.tripplanning.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDate;
import java.time.LocalTime;

public record SharedItineraryItem(
        long itemId,
        @JsonFormat(pattern = "yyyy-MM-dd") LocalDate activityDate,
        @JsonFormat(pattern = "HH:mm") LocalTime startTime,
        @JsonFormat(pattern = "HH:mm") LocalTime endTime,
        String name,
        String locationName,
        String locationAddress
) {
}
