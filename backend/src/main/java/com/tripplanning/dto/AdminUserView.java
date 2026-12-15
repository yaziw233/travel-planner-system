
package com.tripplanning.dto;

import com.tripplanning.entity.User;
import java.time.LocalDateTime;

public record AdminUserView(
        long userId,
        String username,
        String nickname,
        String email,
        String phone,
        String status,
        String systemRole,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static AdminUserView from(User user) {
        return new AdminUserView(
                user.userId(),
                user.username(),
                user.nickname(),
                user.email(),
                user.phone(),
                user.status(),
                user.systemRole(),
                user.createdAt(),
                user.updatedAt()
        );
    }
}
