
package com.tripplanning.controller;

import com.tripplanning.auth.AuthContext;
import com.tripplanning.common.ApiResponse;
import com.tripplanning.dto.AdminUserPage;
import com.tripplanning.dto.AdminUserStatusRequest;
import com.tripplanning.dto.AdminUserView;
import com.tripplanning.entity.User;
import com.tripplanning.service.AdminUserService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users")
@Validated
public class AdminUserController {

    private final AuthContext auth;
    private final AdminUserService users;

    public AdminUserController(
            AuthContext auth,
            AdminUserService users
    ) {
        this.auth = auth;
        this.users = users;
    }

    @GetMapping
    public ApiResponse<AdminUserPage> list(
            @RequestParam(defaultValue = "1")
            @Min(1) int page,

            @RequestParam(defaultValue = "10")
            @Min(1) @Max(100) int pageSize,

            @RequestParam(required = false)
            @Size(max = 100) String keyword,

            @RequestParam(required = false)
            @Size(max = 20) String status
    ) {
        auth.requireAdmin();

        return ApiResponse.ok(
                users.search(page, pageSize, keyword, status)
        );
    }

    @PatchMapping("/{userId}/status")
    public ApiResponse<AdminUserView> updateStatus(
            @PathVariable @Min(1) long userId,
            @Valid @RequestBody AdminUserStatusRequest request
    ) {
        User admin = auth.requireAdmin();

        return ApiResponse.ok(
                users.updateStatus(
                        admin.userId(),
                        userId,
                        request.status()
                )
        );
    }
}
