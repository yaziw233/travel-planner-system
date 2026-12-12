package com.tripplanning.dto;

import com.tripplanning.entity.User;

public record UserProfile(
        long userId,
        String username,
        String nickname,
        String email,
        String phone,
        String systemRole
) {
    public static UserProfile from(User user) {
        return new UserProfile(user.userId(), user.username(), user.nickname(),
                user.email(), user.phone(), user.systemRole());
    }
}
