package com.xu.kiko.server.auth.dto;

import com.xu.kiko.server.user.UserResponse;

/**
 * 认证成功响应 DTO
 *
 * @param user 当前用户公开信息
 * @param accessToken JWT access token
 * @param refreshToken refresh token
 */
public record AuthResponse(
        UserResponse user,
        String accessToken,
        String refreshToken
) {
}
