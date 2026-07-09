package com.xu.kiko.server.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * 登录请求 DTO
 * 对应 POST /api/v1/auth/login 的请求体
 *
 * @param email 邮箱账号
 * @param password 明文密码
 */
public record LoginRequest(
        @NotBlank @Email @Size(max = 255) String email,
        @NotBlank @Size(max = 72) String password
) {
}
