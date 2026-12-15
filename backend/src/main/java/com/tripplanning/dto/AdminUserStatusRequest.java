
package com.tripplanning.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record AdminUserStatusRequest(
        @NotBlank
        @Pattern(
                regexp = "(?i)(ACTIVE|DISABLED)",
                message = "用户状态只能是 ACTIVE 或 DISABLED"
        )
        String status
) {
}
