package com.xu.kiko.server.common;

/**
 * 后端统一响应结构
 * 成功时 data 有值，失败时 error 有值
 *
 * @param data 接口成功返回的数据
 * @param error 接口失败返回的错误信息
 * @param <T> 数据类型
 */
public record ApiResponse<T>(
        T data,
        ApiError error
) {
    /**
     * 构造成功响应
     *
     * @param data 响应数据
     * @return 统一成功响应
     * @param <T> 数据类型
     */
    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(data, null);
    }

    /**
     * 构造失败响应
     *
     * @param errorCode 错误码
     * @return 统一失败响应
     */
    public static ApiResponse<Void> failure(ErrorCode errorCode) {
        return new ApiResponse<>(null, ApiError.from(errorCode));
    }

    /**
     * 构造带自定义消息的失败响应
     *
     * @param errorCode 错误码
     * @param message 错误消息
     * @return 统一失败响应
     */
    public static ApiResponse<Void> failure(ErrorCode errorCode, String message) {
        return new ApiResponse<>(null, new ApiError(errorCode.name(), message));
    }
}
