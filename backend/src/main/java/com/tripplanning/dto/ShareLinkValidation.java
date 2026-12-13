package com.tripplanning.dto;

import java.time.LocalDateTime;

public record ShareLinkValidation(
        boolean valid,
        LocalDateTime expiresAt,
        String message
) {
}
