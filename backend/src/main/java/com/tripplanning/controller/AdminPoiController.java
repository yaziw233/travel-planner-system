
package com.tripplanning.controller;

import com.tripplanning.auth.AuthContext;
import com.tripplanning.common.ApiResponse;
import com.tripplanning.dto.PoiRequest;
import com.tripplanning.dto.PoiStatusRequest;
import com.tripplanning.entity.Poi;
import com.tripplanning.service.PoiService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/pois")
@Validated
public class AdminPoiController {

    private final AuthContext auth;
    private final PoiService pois;

    public AdminPoiController(
            AuthContext auth,
            PoiService pois
    ) {
        this.auth = auth;
        this.pois = pois;
    }

    // 管理员查询全部景点
    @GetMapping
    public ApiResponse<List<Poi>> list(
            @RequestParam(defaultValue = "")
            @Size(max = 100) String keyword,

            @RequestParam(defaultValue = "")
            @Size(max = 100) String city,

            @RequestParam(defaultValue = "")
            @Size(max = 50) String category,

            @RequestParam(defaultValue = "") String status
    ) {
        auth.requireAdmin();

        return ApiResponse.ok(
                pois.adminSearch(
                        keyword,
                        city,
                        category,
                        status
                )
        );
    }

    // 新增景点
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<Poi> create(
            @Valid @RequestBody PoiRequest request
    ) {
        long adminId = auth.requireAdmin().userId();

        return ApiResponse.ok(
                pois.adminCreate(adminId, request)
        );
    }

    // 编辑景点
    @PutMapping("/{poiId}")
    public ApiResponse<Poi> update(
            @PathVariable long poiId,
            @Valid @RequestBody PoiRequest request
    ) {
        long adminId = auth.requireAdmin().userId();

        return ApiResponse.ok(
                pois.adminUpdate(adminId, poiId, request)
        );
    }

    // 停用或恢复景点
    @PatchMapping("/{poiId}/status")
    public ApiResponse<Poi> changeStatus(
            @PathVariable long poiId,
            @Valid @RequestBody PoiStatusRequest request
    ) {
        long adminId = auth.requireAdmin().userId();

        return ApiResponse.ok(
                pois.adminChangeStatus(
                        adminId,
                        poiId,
                        request.status()
                )
        );
    }
}
