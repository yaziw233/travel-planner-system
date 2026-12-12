package com.tripplanning.dto;

import java.time.LocalDateTime;

public record TripMemberView(long memberId, long userId, String username,
                             String nickname, String role, boolean canEditItinerary,
                             LocalDateTime joinedAt) {
}
