package com.tripplanning.controller;

import com.tripplanning.auth.AuthContext;
import com.tripplanning.common.ApiResponse;
import com.tripplanning.dto.ShareLinkCreated;
import com.tripplanning.dto.ShareLinkValidation;
import com.tripplanning.dto.SharedTripView;
import com.tripplanning.service.ShareLinkService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ShareController {

    private final ShareLinkService shares;
    private final AuthContext auth;

    public ShareController(ShareLinkService shares, AuthContext auth) {
        this.shares = shares;
        this.auth = auth;
    }

    // 登录用户调用；Service 内部限制只有项目创建者可以生成。
    @PostMapping("/trips/{tripId}/shares")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ShareLinkCreated> create(@PathVariable long tripId) {
        return ApiResponse.ok(shares.create(tripId, auth.requireUserId()));
    }

    // 登录用户调用；Service 内部限制只有项目创建者可以撤销。
    @DeleteMapping("/trips/{tripId}/shares/{linkId}")
    public ApiResponse<Void> revoke(@PathVariable long tripId, @PathVariable long linkId) {
        shares.revoke(tripId, linkId, auth.requireUserId());
        return ApiResponse.ok(null);
    }

    // 公开接口：无需登录，仅验证链接有效性。
    @GetMapping("/shares/{token}/validate")
    public ApiResponse<ShareLinkValidation> validate(@PathVariable String token) {
        return ApiResponse.ok(shares.validate(token));
    }

    // 公开接口：访客无需登录，只能读取明确公开的行程字段。
    @GetMapping("/shares/{token}")
    public ApiResponse<SharedTripView> view(@PathVariable String token) {
        return ApiResponse.ok(shares.getPublicTrip(token));
    }
}
