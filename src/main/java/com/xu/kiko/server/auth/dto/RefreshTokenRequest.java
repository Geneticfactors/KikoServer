package com.xu.kiko.server.auth.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Refresh token 请求 DTO
 */
public record RefreshTokenRequest(
        @NotBlank String refreshToken
) {
}
