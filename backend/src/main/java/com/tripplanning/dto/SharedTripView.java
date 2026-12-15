package com.tripplanning.dto;

import java.time.LocalDate;
import java.util.List;

public record SharedTripView(
        long tripId,
        String tripName,
        LocalDate startDate,
        LocalDate endDate,
        List<SharedItineraryItem> itinerary
) {
}
