package com.xu.kiko.server.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 注册请求 DTO
 * 对应 POST /api/v1/auth/register 的请求体
 *
 * @param nickname 用户昵称
 * @param email 邮箱账号
 * @param password 明文密码
 */
public record RegisterRequest(
        @NotBlank @Size(max = 64) String nickname,
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank @Size(min = 8, max = 72) String password
) {
}
