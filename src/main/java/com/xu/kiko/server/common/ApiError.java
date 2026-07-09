package com.xu.kiko.server.common;

/**
 * 后端统一错误结构
 *
 * @param code 机器可读错误码
 * @param message 错误提示消息
 */
public record ApiError(
        String code,
        String message
) {
    /**
     * 根据错误码创建错误对象
     *
     * @param errorCode 错误码枚举
     * @return 错误响应对象
     */
    public static ApiError from(ErrorCode errorCode) {
        return new ApiError(errorCode.name(), errorCode.defaultMessage());
    }
}
