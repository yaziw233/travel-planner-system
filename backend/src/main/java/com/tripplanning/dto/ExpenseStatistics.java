package com.tripplanning.dto;

import java.math.BigDecimal;
import java.util.Map;

public record ExpenseStatistics(
        BigDecimal totalAmount,
        BigDecimal averageAmount,
        Long participantCount,
        Map<String, BigDecimal> categoryTotals
) {
}
