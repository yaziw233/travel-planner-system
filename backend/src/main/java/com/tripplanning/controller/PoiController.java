package com.tripplanning.controller;

import com.tripplanning.auth.AuthContext;
import com.tripplanning.common.ApiResponse;
import com.tripplanning.entity.Poi;
import com.tripplanning.service.PoiService;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PoiController {

    private final PoiService pois;
    private final AuthContext auth;

    public PoiController(PoiService pois, AuthContext auth) {
        this.pois = pois;
        this.auth = auth;
    }

    @GetMapping("/api/pois")
    public ApiResponse<List<Poi>> search(
            @RequestParam(defaultValue = "") @Size(max = 100) String keyword,
            @RequestParam(defaultValue = "") @Size(max = 100) String city,
            @RequestParam(defaultValue = "") @Size(max = 50) String category) {
        auth.requireUserId();
        return ApiResponse.ok(pois.search(keyword, city, category));
    }

    @GetMapping("/api/pois/{poiId}")
    public ApiResponse<Poi> get(@PathVariable long poiId) {
        auth.requireUserId();
        return ApiResponse.ok(pois.get(poiId));
    }

    @GetMapping("/api/users/me/favorites")
    public ApiResponse<List<Poi>> listFavorites() {
        return ApiResponse.ok(pois.listFavorites(auth.requireUserId()));
    }

    @PutMapping("/api/users/me/favorites/{poiId}")
    public ApiResponse<Void> addFavorite(@PathVariable long poiId) {
        pois.addFavorite(auth.requireUserId(), poiId);
        return ApiResponse.ok(null);
    }

    @DeleteMapping("/api/users/me/favorites/{poiId}")
    public ApiResponse<Void> removeFavorite(@PathVariable long poiId) {
        pois.removeFavorite(auth.requireUserId(), poiId);
        return ApiResponse.ok(null);
    }
}
