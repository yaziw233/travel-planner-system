
package com.tripplanning.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record Trip(
        long tripId,
        long creatorId,
        String name,
        String destination,
        LocalDate startDate,
        LocalDate endDate,
        int plannedPeople,
        String description,
        String coverImage,
        BigDecimal budget,
        String status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
