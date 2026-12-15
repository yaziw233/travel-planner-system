
package com.tripplanning.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record TripRequest(

        @NotBlank(message = "项目名称不能为空")
        @Size(max = 100, message = "项目名称最多 100 个字符")
        String name,

        @NotBlank(message = "目的地不能为空")
        @Size(max = 100, message = "目的地最多 100 个字符")
        String destination,

        @NotNull(message = "开始日期不能为空")
        LocalDate startDate,

        @NotNull(message = "结束日期不能为空")
        LocalDate endDate,

        @NotNull(message = "计划人数不能为空")
        @Positive(message = "计划人数必须是正整数")
        Integer plannedPeople,

        @Size(max = 500, message = "项目说明最多 500 个字符")
        String description,

        @Size(max = 500, message = "封面路径最多 500 个字符")
        String coverImage,

        @PositiveOrZero(message = "预算不能小于零")
        @Digits(
                integer = 8,
                fraction = 2,
                message = "预算最多 8 位整数和 2 位小数"
        )
        BigDecimal budget
) {
}
