package com.tripplanning.dto;

import java.math.BigDecimal;

public record ExpenseShareView(
        Long participantId,
        BigDecimal shareAmount
) {
}
