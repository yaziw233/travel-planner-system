package com.tripplanning.dto;

import java.time.LocalDateTime;

public record InviteInfo(long tripId, String tripName, String destination,
                         LocalDateTime expiresAt, boolean valid, String message) {
}
