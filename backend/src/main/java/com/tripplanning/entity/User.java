package com.tripplanning.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import java.time.LocalDateTime;

public record User(
        long userId,
        String username,
        @JsonIgnore String passwordHash,
        String nickname,
        String email,
        String phone,
        String status,
        String systemRole,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public boolean isActive() {
        return "ACTIVE".equals(status);
    }
}
