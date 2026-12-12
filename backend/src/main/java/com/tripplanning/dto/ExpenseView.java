package com.tripplanning.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ExpenseView(
        Long expenseId,
        Long tripId,
        Long recorderId,
        Long payerId,
        BigDecimal amount,
        String category,
        LocalDate expenseDate,
        String notes,
        List<ExpenseShareView> shares
) {
}
