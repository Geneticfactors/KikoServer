package com.xu.kiko.server.focus.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

/**
 * 专注记录上传请求 DTO
 * 对应客户端批量上传专注记录中的单条记录
 */
public record FocusSessionRequest(
        @NotNull UUID id,
        UUID taskId,
        @Min(0) long plannedDurationSeconds,
        @Min(0) long focusedDurationSeconds,
        @NotNull Instant startedAt,
        Instant lastStartedAt,
        Instant endedAt,
        @NotBlank @Size(max = 32) String status,
        @NotNull Instant createdAt,
        @NotNull Instant updatedAt,
        Instant deletedAt
) {
}
