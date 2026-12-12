package com.tripplanning.controller;

import com.tripplanning.auth.AuthContext;
import com.tripplanning.common.ApiResponse;
import com.tripplanning.dto.TripRequest;
import com.tripplanning.entity.Trip;
import com.tripplanning.service.TripService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/trips")
public class TripController {

    private final TripService trips;
    private final AuthContext auth;

    public TripController(TripService trips, AuthContext auth) {
        this.trips = trips;
        this.auth = auth;
    }

    @GetMapping
    public ApiResponse<List<Trip>> list(
            @RequestParam(defaultValue = "ACTIVE") String status,
            @RequestParam(required = false) @Size(max = 100) String keyword) {
        return ApiResponse.ok(trips.list(auth.requireUserId(), status, keyword));
    }

    @GetMapping("/{tripId}")
    public ApiResponse<Trip> get(@PathVariable long tripId) {
        return ApiResponse.ok(trips.get(tripId, auth.requireUserId()));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Trip> create(@Valid @RequestBody TripRequest request) {
        return ApiResponse.ok(trips.create(auth.requireUserId(), request));
    }

    @PutMapping("/{tripId}")
    public ApiResponse<Trip> update(@PathVariable long tripId, @Valid @RequestBody TripRequest request) {
        return ApiResponse.ok(trips.update(tripId, auth.requireUserId(), request));
    }

    @PatchMapping("/{tripId}/archive")
    public ApiResponse<Trip> archive(@PathVariable long tripId) {
        return ApiResponse.ok(trips.archive(tripId, auth.requireUserId()));
    }

    @DeleteMapping("/{tripId}")
    public ApiResponse<Void> delete(@PathVariable long tripId) {
        trips.delete(tripId, auth.requireUserId());
        return ApiResponse.ok(null);
    }
}
