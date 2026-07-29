package com.xu.kiko.server.common;

/**
 * 后端统一错误结构
 */
public record ApiError(
        String code,
        String message
) {
    /**
     * 根据错误码创建错误对象
     */
    public static ApiError from(ErrorCode errorCode) {
        return new ApiError(errorCode.name(), errorCode.defaultMessage());
    }
}
