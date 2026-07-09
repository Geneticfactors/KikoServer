package com.xu.kiko.server.auth.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Refresh token 请求 DTO
 *
 * @param refreshToken 客户端保存的 refresh token
 */
public record RefreshTokenRequest(
        @NotBlank String refreshToken
) {
}
