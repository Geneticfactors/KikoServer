package com.xu.kiko.server.common;

/**
 * 业务异常
 * 用于在 Service 层主动抛出可预期的业务错误
 */
public class BusinessException extends RuntimeException {
    // 业务错误码
    private final ErrorCode errorCode;

    /**
     * 使用错误码默认消息创建业务异常
     *
     * @param errorCode 错误码
     */
    public BusinessException(ErrorCode errorCode) {
        super(errorCode.defaultMessage());
        this.errorCode = errorCode;
    }

    /**
     * 使用自定义消息创建业务异常
     *
     * @param errorCode 错误码
     * @param message 自定义错误消息
     */
    public BusinessException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    /**
     * 获取业务错误码
     *
     * @return 错误码
     */
    public ErrorCode errorCode() {
        return errorCode;
    }
}
