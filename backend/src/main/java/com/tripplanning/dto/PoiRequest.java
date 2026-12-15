
package com.tripplanning.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record PoiRequest(
        @NotBlank
        @Size(max = 150)
        String name,

        @NotBlank
        @Size(max = 100)
        String city,

        @NotBlank
        @Size(max = 50)
        String category,

        @Size(max = 255)
        String address,

        @DecimalMin("-90.0")
        @DecimalMax("90.0")
        BigDecimal latitude,

        @DecimalMin("-180.0")
        @DecimalMax("180.0")
        BigDecimal longitude,

        @Size(max = 5000)
        String intro,

        @Min(1)
        @Max(1440)
        Integer suggestedDuration
) {
}
