package com.xu.kiko.server.common;

import org.springframework.http.HttpStatus;

/**
 * 业务错误码枚举
 * 统一维护错误码、HTTP 状态码和默认提示文案
 */
public enum ErrorCode {
    // 请求参数无效
    INVALID_REQUEST(HttpStatus.BAD_REQUEST, "Invalid request"),

    // 未登录或 Token 无效
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "Unauthorized"),

    // 已登录但无权限访问
    FORBIDDEN(HttpStatus.FORBIDDEN, "Forbidden"),

    // 资源不存在
    NOT_FOUND(HttpStatus.NOT_FOUND, "Resource not found"),

    // 邮箱已被注册
    EMAIL_ALREADY_REGISTERED(HttpStatus.CONFLICT, "Email already registered"),

    // 邮箱或密码错误
    INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "Invalid email or password"),

    // Refresh token 无效或已过期
    INVALID_REFRESH_TOKEN(HttpStatus.UNAUTHORIZED, "Invalid refresh token"),

    // 服务端内部错误
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error");

    // 对应 HTTP 状态码
    private final HttpStatus httpStatus;

    // 默认错误消息
    private final String defaultMessage;

    ErrorCode(HttpStatus httpStatus, String defaultMessage) {
        this.httpStatus = httpStatus;
        this.defaultMessage = defaultMessage;
    }

    /**
     * 获取错误对应的 HTTP 状态码
     *
     * @return HTTP 状态码
     */
    public HttpStatus httpStatus() {
        return httpStatus;
    }

    /**
     * 获取默认错误消息
     *
     * @return 默认错误消息
     */
    public String defaultMessage() {
        return defaultMessage;
    }
}
