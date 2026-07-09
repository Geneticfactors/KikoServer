package com.xu.kiko.server.auth;

import com.xu.kiko.server.common.BusinessException;
import com.xu.kiko.server.common.ErrorCode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

/**
 * Refresh token 服务
 * 负责签发、校验和撤销 refresh token
 */
@Service
public class RefreshTokenService {
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final RefreshTokenRepository refreshTokenRepository;
    private final long expirationDays;

    public RefreshTokenService(
            RefreshTokenRepository refreshTokenRepository,
            @Value("${kiko.jwt.refresh-token-expiration-days}") long expirationDays
    ) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.expirationDays = expirationDays;
    }

    /**
     * 为用户创建新的 refresh token
     *
     * @param userId 用户 ID
     * @return 原始 refresh token，仅返回给客户端一次
     */
    public String create(UUID userId) {
        String token = randomToken();
        Instant now = Instant.now();

        RefreshTokenEntity entity = new RefreshTokenEntity();
        entity.setId(UUID.randomUUID());
        entity.setUserId(userId);
        entity.setTokenHash(hash(token));
        entity.setExpiresAt(now.plusSeconds(expirationDays * 24 * 60 * 60));
        entity.setCreatedAt(now);

        refreshTokenRepository.save(entity);
        return token;
    }

    /**
     * 校验 refresh token 并返回所属用户 ID
     *
     * @param token 原始 refresh token
     * @return 用户 ID
     */
    public UUID requireValidUserId(String token) {
        RefreshTokenEntity entity = refreshTokenRepository.findByTokenHash(hash(token))
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_REFRESH_TOKEN));

        if (entity.getRevokedAt() != null || !entity.getExpiresAt().isAfter(Instant.now())) {
            throw new BusinessException(ErrorCode.INVALID_REFRESH_TOKEN);
        }

        return entity.getUserId();
    }

    /**
     * 撤销 refresh token；幂等处理，未知 token 不暴露额外信息
     *
     * @param token 原始 refresh token
     */
    public void revoke(String token) {
        refreshTokenRepository.findByTokenHash(hash(token))
                .filter(entity -> entity.getRevokedAt() == null)
                .ifPresent(entity -> {
                    entity.setRevokedAt(Instant.now());
                    refreshTokenRepository.save(entity);
                });
    }

    private String randomToken() {
        byte[] bytes = new byte[64];
        SECURE_RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hash(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashed = digest.digest(token.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(hashed);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available", exception);
        }
    }
}
