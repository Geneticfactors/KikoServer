package com.xu.kiko.server.auth;

import com.xu.kiko.server.user.CurrentUserPrincipal;
import com.xu.kiko.server.user.UserEntity;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;

/**
 * JWT Token 提供器
 * 负责生成 access token 和解析请求中的 token
 */
@Component
public class JwtTokenProvider {
    // JWT 签名密钥
    private final SecretKey secretKey;

    // access token 有效期，单位分钟
    private final long expirationMinutes;

    public JwtTokenProvider(
            @Value("${kiko.jwt.access-token-secret}") String secret,
            @Value("${kiko.jwt.access-token-expiration-minutes}") long expirationMinutes
    ) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMinutes = expirationMinutes;
    }

    /**
     * 创建 access token
     *
     * @param user 用户实体
     * @return JWT access token
     */
    public String createAccessToken(UserEntity user) {
        Instant now = Instant.now();
        Instant expiresAt = now.plusSeconds(expirationMinutes * 60);

        return Jwts.builder()
                .subject(user.getId().toString())
                .claim("email", user.getEmail())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .signWith(secretKey)
                .compact();
    }

    /**
     * 解析 access token
     *
     * @param token JWT access token
     * @return 当前用户主体
     */
    public CurrentUserPrincipal parse(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        return new CurrentUserPrincipal(UUID.fromString(claims.getSubject()), claims.get("email", String.class));
    }
}
