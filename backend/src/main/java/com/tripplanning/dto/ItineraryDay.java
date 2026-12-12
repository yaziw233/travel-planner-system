package com.tripplanning.dto;

import com.tripplanning.entity.ItineraryItem;
import java.time.LocalDate;
import java.util.List;

public record ItineraryDay(long tripId, LocalDate activityDate, List<LocalDate> dates, List<ItineraryItem> items) {
}
