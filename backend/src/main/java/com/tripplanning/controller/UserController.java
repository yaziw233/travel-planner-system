package com.tripplanning.controller;

import com.tripplanning.auth.AuthContext;
import com.tripplanning.common.ApiResponse;
import com.tripplanning.dto.ProfilePatch;
import com.tripplanning.dto.UserProfile;
import com.tripplanning.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserController {

    private final UserService userService;
    private final AuthContext authContext;

    public UserController(UserService userService, AuthContext authContext) {
        this.userService = userService;
        this.authContext = authContext;
    }

    @PatchMapping("/api/users/me")
    public ResponseEntity<ApiResponse<UserProfile>> updateProfile(@Valid @RequestBody ProfilePatch patch) {
        UserProfile profile = userService.updateProfile(authContext.requireUserId(), patch);
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(ApiResponse.ok(profile));
    }
}
