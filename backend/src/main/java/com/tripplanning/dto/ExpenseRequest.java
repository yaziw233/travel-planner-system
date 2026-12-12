
package com.tripplanning.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ExpenseRequest(

        @NotNull(message = "付款人不能为空")
        @Positive(message = "付款人ID必须大于0")
        Long payerId,

        @NotNull(message = "费用金额不能为空")
        @DecimalMin(value = "0.01", message = "费用金额必须大于0")
        @Digits(integer = 8, fraction = 2, message = "金额最多保留两位小数")
        BigDecimal amount,

        @NotNull(message = "费用类别不能为空")
        @Pattern(
                regexp = "交通|住宿|餐饮|门票|其他",
                message = "费用类别不正确"
        )
        String category,

        @NotNull(message = "费用日期不能为空")
        LocalDate expenseDate,

        @Size(max = 500, message = "备注最多500个字符")
        String notes,

        @NotEmpty(message = "至少选择一名分摊成员")
        List<@NotNull @Positive Long> participantIds
) {
}
