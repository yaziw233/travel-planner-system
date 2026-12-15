package com.tripplanning.dto;

import java.time.LocalDateTime;

public record OperationLogView(
        long logId,
        long operatorId,
        String operatorUsername,
        Long tripId,
        String actionType,
        String targetType,
        long targetId,
        String beforeData,
        String afterData,
        LocalDateTime createdAt
) {
}