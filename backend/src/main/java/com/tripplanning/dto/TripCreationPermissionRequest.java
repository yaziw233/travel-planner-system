
package com.tripplanning.dto;

import jakarta.validation.constraints.NotNull;

public record TripCreationPermissionRequest(
        @NotNull Boolean enabled
) {
}
