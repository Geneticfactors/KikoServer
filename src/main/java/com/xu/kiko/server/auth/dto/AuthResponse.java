package com.xu.kiko.server.auth.dto;

import com.xu.kiko.server.user.UserResponse;

/**
 * 认证成功响应 DTO
 */
public record AuthResponse(
        UserResponse user,
        String accessToken,
        String refreshToken
) {
}
