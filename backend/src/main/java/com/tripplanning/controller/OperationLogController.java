
package com.tripplanning.controller;

import com.tripplanning.auth.AuthContext;
import com.tripplanning.common.ApiResponse;
import com.tripplanning.dto.OperationLogPage;
import com.tripplanning.service.OperationLogService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/operation-logs")
@Validated
public class OperationLogController {

    private final AuthContext auth;
    private final OperationLogService logs;

    public OperationLogController(
            AuthContext auth,
            OperationLogService logs
    ) {
        this.auth = auth;
        this.logs = logs;
    }

    @GetMapping
    public ApiResponse<OperationLogPage> list(
            @RequestParam(defaultValue = "1")
            @Min(1) int page,

            @RequestParam(defaultValue = "10")
            @Min(1) @Max(100) int pageSize,

            @RequestParam(required = false)
            @Size(max = 100) String keyword,

            @RequestParam(required = false)
            @Size(max = 30) String actionType,

            @RequestParam(required = false)
            @Size(max = 30) String targetType,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime startTime,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime endTime
    ) {
        // 必须在执行查询之前验证管理员身份
        auth.requireAdmin();

        OperationLogPage result = logs.search(
                page,
                pageSize,
                keyword,
                actionType,
                targetType,
                startTime,
                endTime
        );

        return ApiResponse.ok(result);
    }
}