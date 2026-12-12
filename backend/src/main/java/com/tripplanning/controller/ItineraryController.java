package com.tripplanning.controller;

import com.tripplanning.auth.AuthContext;
import com.tripplanning.common.ApiResponse;
import com.tripplanning.dto.ItineraryDay;
import com.tripplanning.dto.ItineraryRequest;
import com.tripplanning.entity.ItineraryItem;
import com.tripplanning.service.ItineraryService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/trips/{tripId}")
public class ItineraryController {

    private final ItineraryService itinerary;
    private final AuthContext auth;

    public ItineraryController(ItineraryService itinerary, AuthContext auth) {
        this.itinerary = itinerary;
        this.auth = auth;
    }

    @GetMapping("/itinerary")
    public ApiResponse<ItineraryDay> getDay(
            @PathVariable long tripId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ApiResponse.ok(itinerary.getDay(tripId, auth.requireUserId(), date));
    }

    @PostMapping("/items")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ItineraryItem> create(
            @PathVariable long tripId, @Valid @RequestBody ItineraryRequest request) {
        return ApiResponse.ok(itinerary.create(tripId, auth.requireUserId(), request));
    }

    @PutMapping("/items/{itemId}")
    public ApiResponse<ItineraryItem> update(
            @PathVariable long tripId, @PathVariable long itemId, @Valid @RequestBody ItineraryRequest request) {
        return ApiResponse.ok(itinerary.update(tripId, itemId, auth.requireUserId(), request));
    }

    @DeleteMapping("/items/{itemId}")
    public ApiResponse<Void> delete(@PathVariable long tripId, @PathVariable long itemId,
                                    @RequestParam @PositiveOrZero int version) {
        itinerary.delete(tripId, itemId, auth.requireUserId(), version);
        return ApiResponse.ok(null);
    }
}
