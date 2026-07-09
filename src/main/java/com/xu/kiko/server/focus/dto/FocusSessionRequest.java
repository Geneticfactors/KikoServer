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
 *
 * @param id 专注记录 ID
 * @param taskId 关联任务 ID
 * @param plannedDurationSeconds 计划专注时长，单位秒
 * @param focusedDurationSeconds 实际专注时长，单位秒
 * @param startedAt 首次开始时间
 * @param lastStartedAt 最近一次开始时间
 * @param endedAt 结束时间
 * @param status 专注状态
 * @param createdAt 创建时间
 * @param updatedAt 更新时间
 * @param deletedAt 软删除时间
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
