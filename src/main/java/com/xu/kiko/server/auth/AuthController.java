package com.xu.kiko.server.auth;

import com.xu.kiko.server.auth.dto.AuthResponse;
import com.xu.kiko.server.auth.dto.LoginRequest;
import com.xu.kiko.server.auth.dto.RefreshTokenRequest;
import com.xu.kiko.server.auth.dto.RegisterRequest;
import com.xu.kiko.server.common.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证控制器
 * 提供注册、登录、刷新 token 和退出登录接口
 */
@RestController
public class AuthController {
    // 认证业务服务
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * 注册新用户
     *
     * @param request 注册请求
     * @return 用户信息、access token 和 refresh token
     */
    @PostMapping("/api/v1/auth/register")
    public ApiResponse<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.success(authService.register(request));
    }

    /**
     * 用户登录
     *
     * @param request 登录请求
     * @return 用户信息、access token 和 refresh token
     */
    @PostMapping("/api/v1/auth/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.success(authService.login(request));
    }

    /**
     * 刷新 token
     *
     * @param request refresh token 请求
     * @return 用户信息、新 access token 和新 refresh token
     */
    @PostMapping("/api/v1/auth/refresh")
    public ApiResponse<AuthResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return ApiResponse.success(authService.refresh(request));
    }

    /**
     * 退出登录
     *
     * @param request refresh token 请求
     * @return 空成功响应
     */
    @PostMapping("/api/v1/auth/logout")
    public ApiResponse<Void> logout(@Valid @RequestBody RefreshTokenRequest request) {
        authService.logout(request);
        return ApiResponse.success(null);
    }
}
