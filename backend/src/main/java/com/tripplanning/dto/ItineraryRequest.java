package com.tripplanning.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalTime;

public record ItineraryRequest(
        @NotBlank(message = "活动名称不能为空")
        @Size(max = 100, message = "活动名称最多 100 个字符")
        String name,
        @NotNull(message = "活动日期不能为空") LocalDate activityDate,
        @NotNull(message = "开始时间不能为空") LocalTime startTime,
        @NotNull(message = "结束时间不能为空") LocalTime endTime,
        @Size(max = 30, message = "活动类型最多 30 个字符") String activityType,
        @Positive(message = "景点 ID 必须大于零") Long poiId,
        @Size(max = 150, message = "地点名称最多 150 个字符") String locationName,
        @Size(max = 255, message = "地点地址最多 255 个字符") String locationAddress,
        @Size(max = 500, message = "活动备注最多 500 个字符") String notes,
        @PositiveOrZero(message = "活动版本必须大于或等于零") Integer version
) {
}
