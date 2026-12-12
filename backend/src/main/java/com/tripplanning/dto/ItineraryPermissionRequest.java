package com.tripplanning.dto;

import jakarta.validation.constraints.NotNull;

public record ItineraryPermissionRequest(@NotNull Boolean canEditItinerary) {
}
