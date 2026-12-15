package com.tripplanning.dto;

import java.time.LocalDateTime;

public record ShareLinkCreated(
        long linkId,
        long tripId,
        String token,
        String sharePath,
        LocalDateTime expiresAt
) {
}
