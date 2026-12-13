package com.tripplanning.dto;

import java.time.LocalDateTime;

public record InviteCreated(long inviteId, long tripId, String token,
                            String invitePath, LocalDateTime expiresAt) {
}
