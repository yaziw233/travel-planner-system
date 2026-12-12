package com.tripplanning.entity;

import java.time.LocalDateTime;

public record TripInvite(long inviteId, long tripId, long creatorId, String token,
                         LocalDateTime expiresAt, LocalDateTime revokedAt,
                         String status, LocalDateTime createdAt) {
}
