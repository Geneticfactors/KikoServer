package com.xu.kiko.server.focus.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * 专注记录批量上传请求 DTO
 */
public record FocusSessionBatchRequest(
        @NotNull List<@Valid FocusSessionRequest> focusSessions
) {
}
