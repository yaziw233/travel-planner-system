package com.tripplanning.controller;

import com.tripplanning.auth.AuthContext;
import com.tripplanning.common.ApiResponse;
import com.tripplanning.dto.ExpenseRequest;
import com.tripplanning.dto.ExpenseView;
import com.tripplanning.dto.ExpenseStatistics;
import com.tripplanning.service.ExpenseService;

import jakarta.validation.Valid;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/trips/{tripId}")
public class ExpenseController {

    private final ExpenseService expenseService;
    private final AuthContext auth;

    public ExpenseController(
            ExpenseService expenseService,
            AuthContext auth) {

        this.expenseService = expenseService;
        this.auth = auth;
    }

    // 新增费用
    @PostMapping("/expenses")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ExpenseView> create(
            @PathVariable Long tripId,
            @Valid @RequestBody ExpenseRequest request) {

        return ApiResponse.ok(
                expenseService.create(
                        tripId,
                        auth.requireUserId(),
                        request
                )
        );
    }

    // 查询费用列表
    @GetMapping("/expenses")
    public ApiResponse<List<ExpenseView>> list(
            @PathVariable Long tripId) {

        return ApiResponse.ok(
                expenseService.list(
                        tripId,
                        auth.requireUserId()
                )
        );
    }

    // 修改费用
    @PutMapping("/expenses/{expenseId}")
    public ApiResponse<ExpenseView> update(
            @PathVariable Long tripId,
            @PathVariable Long expenseId,
            @Valid @RequestBody ExpenseRequest request) {

        return ApiResponse.ok(
                expenseService.update(
                        tripId,
                        expenseId,
                        auth.requireUserId(),
                        request
                )
        );
    }

    // 删除费用
    @DeleteMapping("/expenses/{expenseId}")
    public ApiResponse<Void> delete(
            @PathVariable Long tripId,
            @PathVariable Long expenseId) {

        expenseService.delete(
                tripId,
                expenseId,
                auth.requireUserId()
        );

        return ApiResponse.ok(null);
    }

    // 查询费用统计
    @GetMapping("/expenses/statistics")
    public ApiResponse<ExpenseStatistics> statistics(
            @PathVariable Long tripId) {

        return ApiResponse.ok(
                expenseService.statistics(
                        tripId,
                        auth.requireUserId()
                )
        );
    }
}

