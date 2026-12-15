
package com.tripplanning.controller;

import com.tripplanning.auth.AuthContext;
import com.tripplanning.common.ApiResponse;
import com.tripplanning.dto.TripCreationPermissionRequest;
import com.tripplanning.service.SystemSettingService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/system-settings")
public class AdminSystemSettingController {

    private final AuthContext auth;
    private final SystemSettingService settings;

    public AdminSystemSettingController(
            AuthContext auth,
            SystemSettingService settings
    ) {
        this.auth = auth;
        this.settings = settings;
    }

    public record PermissionView(
            boolean enabled
    ) {
    }

    // 查询当前创建旅行权限
    @GetMapping("/trip-creation")
    public ApiResponse<PermissionView> get() {
        auth.requireAdmin();

        return ApiResponse.ok(
                new PermissionView(
                        settings.isTripCreationEnabled()
                )
        );
    }

    // 修改创建旅行权限
    @PatchMapping("/trip-creation")
    public ApiResponse<PermissionView> update(
            @Valid @RequestBody
            TripCreationPermissionRequest request
    ) {
        long adminId = auth.requireAdmin().userId();

        boolean enabled = settings.updateTripCreation(
                adminId,
                request.enabled()
        );

        return ApiResponse.ok(
                new PermissionView(enabled)
        );
    }
}
