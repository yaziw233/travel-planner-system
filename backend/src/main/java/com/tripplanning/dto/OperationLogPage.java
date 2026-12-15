package com.tripplanning.dto;

import java.util.List;

public record OperationLogPage(
        List<OperationLogView> records,
        long total,
        int page,
        int pageSize
) {
}