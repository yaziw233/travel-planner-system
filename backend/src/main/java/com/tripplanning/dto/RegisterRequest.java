package com.tripplanning.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "用户名不能为空")
        @Size(max = 50, message = "用户名最多 50 个字符")
        @Pattern(regexp = "\\S+", message = "用户名不能包含空格")
        String username,
        @NotBlank(message = "密码不能为空")
        @Size(max = 72, message = "密码最多 72 个字符")
        String password,
        @Email(message = "邮箱格式不正确")
        @Size(max = 254, message = "邮箱最多 254 个字符")
        String email
) {
}
