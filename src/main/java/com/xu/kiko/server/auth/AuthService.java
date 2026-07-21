package com.xu.kiko.server.auth;

import com.xu.kiko.server.auth.dto.AuthResponse;
import com.xu.kiko.server.auth.dto.LoginRequest;
import com.xu.kiko.server.auth.dto.RefreshTokenRequest;
import com.xu.kiko.server.auth.dto.RegisterRequest;
import com.xu.kiko.server.common.BusinessException;
import com.xu.kiko.server.common.ErrorCode;
import com.xu.kiko.server.pair.InviteCodeGenerator;
import com.xu.kiko.server.user.UserEntity;
import com.xu.kiko.server.user.UserRepository;
import com.xu.kiko.server.user.UserResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

/**
 * 认证业务服务
 * 负责注册、登录、密码校验和 Token 签发
 */
@Service
public class AuthService {
    // 用户仓库
    private final UserRepository userRepository;

    // 密码服务
    private final PasswordService passwordService;

    // JWT Token 提供器
    private final JwtTokenProvider jwtTokenProvider;

    // Refresh token 服务
    private final RefreshTokenService refreshTokenService;

    // 结对邀请码生成器
    private final InviteCodeGenerator inviteCodeGenerator;

    public AuthService(
            UserRepository userRepository,
            PasswordService passwordService,
            JwtTokenProvider jwtTokenProvider,
            RefreshTokenService refreshTokenService,
            InviteCodeGenerator inviteCodeGenerator
    ) {
        this.userRepository = userRepository;
        this.passwordService = passwordService;
        this.jwtTokenProvider = jwtTokenProvider;
        this.refreshTokenService = refreshTokenService;
        this.inviteCodeGenerator = inviteCodeGenerator;
    }

    /**
     * 注册新用户
     *
     * @param request 注册请求
     * @return 认证成功响应
     */
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        if (userRepository.existsByEmail(email)) {
            throw new BusinessException(ErrorCode.EMAIL_ALREADY_REGISTERED);
        }

        Instant now = Instant.now();
        UserEntity user = new UserEntity();
        user.setId(UUID.randomUUID());
        user.setNickname(request.nickname().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordService.hash(request.password()));
        user.setInviteCode(generateUniqueInviteCode());
        user.setCreatedAt(now);
        user.setUpdatedAt(now);
        user.setLastLoginAt(now);

        UserEntity saved = userRepository.save(user);
        return authResponse(saved);
    }

    /**
     * 用户登录
     *
     * @param request 登录请求
     * @return 认证成功响应
     */
    @Transactional
    public AuthResponse login(LoginRequest request) {
        UserEntity user = userRepository.findByEmail(normalizeEmail(request.email()))
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_CREDENTIALS));

        if (!passwordService.matches(request.password(), user.getPasswordHash())) {
            throw new BusinessException(ErrorCode.INVALID_CREDENTIALS);
        }

        Instant now = Instant.now();
        user.setLastLoginAt(now);
        user.setUpdatedAt(now);
        UserEntity saved = userRepository.save(user);

        return authResponse(saved);
    }

    /**
     * 使用 refresh token 换取新的 access token 和 refresh token
     *
     * @param request refresh token 请求
     * @return 认证成功响应
     */
    @Transactional
    public AuthResponse refresh(RefreshTokenRequest request) {
        UUID userId = refreshTokenService.requireValidUserId(request.refreshToken());
        refreshTokenService.revoke(request.refreshToken());

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_REFRESH_TOKEN));

        return authResponse(user);
    }

    /**
     * 退出登录并撤销 refresh token
     *
     * @param request refresh token 请求
     */
    @Transactional
    public void logout(RefreshTokenRequest request) {
        refreshTokenService.revoke(request.refreshToken());
    }

    /**
     * 规范化邮箱
     *
     * @param email 原始邮箱
     * @return 小写且去除首尾空格后的邮箱
     */
    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String generateUniqueInviteCode() {
        for (int attempt = 0; attempt < 20; attempt++) {
            String inviteCode = inviteCodeGenerator.generate();
            if (!userRepository.existsByInviteCode(inviteCode)) {
                return inviteCode;
            }
        }
        throw new BusinessException(ErrorCode.INTERNAL_ERROR, "Unable to generate invite code");
    }

    private AuthResponse authResponse(UserEntity user) {
        return new AuthResponse(
                UserResponse.from(user),
                jwtTokenProvider.createAccessToken(user),
                refreshTokenService.create(user.getId())
        );
    }
}
