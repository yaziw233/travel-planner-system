package com.tripplanning.controller;

import com.tripplanning.auth.AuthContext;
import com.tripplanning.common.ApiResponse;
import com.tripplanning.dto.InviteCreated;
import com.tripplanning.dto.InviteInfo;
import com.tripplanning.dto.ItineraryPermissionRequest;
import com.tripplanning.dto.TripMemberView;
import com.tripplanning.service.TripCollaborationService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class TripCollaborationController {

    private final TripCollaborationService collaboration;
    private final AuthContext auth;

    public TripCollaborationController(TripCollaborationService collaboration, AuthContext auth) {
        this.collaboration = collaboration;
        this.auth = auth;
    }

    @PostMapping("/trips/{tripId}/invites")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<InviteCreated> createInvite(@PathVariable long tripId) {
        return ApiResponse.ok(collaboration.createInvite(tripId, auth.requireUserId()));
    }

    // 邀请验证接口允许未登录访问；真正加入项目仍要求登录。
    @GetMapping("/invites/{token}")
    public ApiResponse<InviteInfo> verifyInvite(@PathVariable String token) {
        return ApiResponse.ok(collaboration.verifyInvite(token));
    }

    @PostMapping("/invites/{token}/join")
    public ApiResponse<TripMemberView> join(@PathVariable String token) {
        return ApiResponse.ok(collaboration.joinByInvite(token, auth.requireUserId()));
    }

    @GetMapping("/trips/{tripId}/members")
    public ApiResponse<List<TripMemberView>> listMembers(@PathVariable long tripId) {
        return ApiResponse.ok(collaboration.listMembers(tripId, auth.requireUserId()));
    }

    @PatchMapping("/trips/{tripId}/members/{userId}/itinerary-permission")
    public ApiResponse<TripMemberView> setItineraryPermission(
            @PathVariable long tripId, @PathVariable long userId,
            @Valid @RequestBody ItineraryPermissionRequest request) {
        return ApiResponse.ok(collaboration.setItineraryPermission(
                tripId, userId, auth.requireUserId(), request.canEditItinerary()));
    }

    @DeleteMapping("/trips/{tripId}/members/{userId}")
    public ApiResponse<Void> removeMember(@PathVariable long tripId, @PathVariable long userId) {
        collaboration.removeMember(tripId, userId, auth.requireUserId());
        return ApiResponse.ok(null);
    }
}
