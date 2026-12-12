package com.tripplanning.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ProfilePatch(
        @Size(max = 50, message = "昵称最多 50 个字符")
        String nickname,
        @Email(message = "邮箱格式不正确")
        @Size(max = 254, message = "邮箱最多 254 个字符")
        String email,
        @Pattern(regexp = "^$|[+]?[0-9][0-9 ()-]{2,30}", message = "电话号码格式不正确")
        @Size(max = 32, message = "电话号码最多 32 个字符")
        String phone
) {
}
