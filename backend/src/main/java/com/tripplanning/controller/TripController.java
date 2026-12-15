
package com.tripplanning.controller;

import com.tripplanning.auth.AuthContext;
import com.tripplanning.common.ApiResponse;
import com.tripplanning.dto.TripRequest;
import com.tripplanning.entity.Trip;
import com.tripplanning.entity.User;
import com.tripplanning.service.SystemSettingService;
import com.tripplanning.service.TripService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/trips")
public class TripController {

    private final TripService trips;
    private final AuthContext auth;
    private final SystemSettingService settings;

    public TripController(
            TripService trips,
            AuthContext auth,
            SystemSettingService settings
    ) {
        this.trips = trips;
        this.auth = auth;
        this.settings = settings;
    }

    // 创建权限查询结果
    public record CreationPermissionView(
            boolean enabled,
            boolean admin,
            boolean allowed
    ) {
    }

    // 查询当前用户是否可以创建旅行
    @GetMapping("/creation-permission")
    public ApiResponse<CreationPermissionView> creationPermission() {

        User user = auth.requireUser();

        boolean admin = "ADMIN".equals(user.systemRole());
        boolean enabled = settings.isTripCreationEnabled();

        // 管理员不受普通用户权限开关限制
        boolean allowed = admin || enabled;

        return ApiResponse.ok(
                new CreationPermissionView(
                        enabled,
                        admin,
                        allowed
                )
        );
    }

    // 查询旅行列表
    @GetMapping
    public ApiResponse<List<Trip>> list(
            @RequestParam(defaultValue = "ACTIVE") String status,
            @RequestParam(required = false)
            @Size(max = 100) String keyword
    ) {
        return ApiResponse.ok(
                trips.list(auth.requireUserId(), status, keyword)
        );
    }

    // 查询旅行详情
    @GetMapping("/{tripId}")
    public ApiResponse<Trip> get(
            @PathVariable long tripId
    ) {
        return ApiResponse.ok(
                trips.get(tripId, auth.requireUserId())
        );
    }

    // 创建旅行
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Trip> create(
            @Valid @RequestBody TripRequest request
    ) {
        return ApiResponse.ok(
                trips.create(auth.requireUserId(), request)
        );
    }

    // 修改旅行
    @PutMapping("/{tripId}")
    public ApiResponse<Trip> update(
            @PathVariable long tripId,
            @Valid @RequestBody TripRequest request
    ) {
        return ApiResponse.ok(
                trips.update(tripId, auth.requireUserId(), request)
        );
    }

    // 归档旅行
    @PatchMapping("/{tripId}/archive")
    public ApiResponse<Trip> archive(
            @PathVariable long tripId
    ) {
        return ApiResponse.ok(
                trips.archive(tripId, auth.requireUserId())
        );
    }

    // 删除旅行
    @DeleteMapping("/{tripId}")
    public ApiResponse<Void> delete(
            @PathVariable long tripId
    ) {
        trips.delete(tripId, auth.requireUserId());
        return ApiResponse.ok(null);
    }
}
