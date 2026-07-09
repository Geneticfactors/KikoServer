package com.xu.kiko.server.task.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

/**
 * 任务上传请求 DTO
 * 对应客户端批量上传任务中的单个任务
 *
 * @param id 任务 ID
 * @param title 任务标题
 * @param note 任务备注
 * @param category 任务分类
 * @param estimatedPomodoros 预计番茄钟数量
 * @param completedPomodoros 已完成番茄钟数量
 * @param completed 是否已完成
 * @param createdAt 创建时间
 * @param completedAt 完成时间
 * @param updatedAt 更新时间
 * @param deletedAt 软删除时间
 */
public record TaskRequest(
        @NotNull UUID id,
        @NotBlank @Size(max = 120) String title,
        String note,
        @NotBlank @Size(max = 32) String category,
        @Min(0) int estimatedPomodoros,
        @Min(0) int completedPomodoros,
        boolean completed,
        @NotNull Instant createdAt,
        Instant completedAt,
        @NotNull Instant updatedAt,
        Instant deletedAt
) {
}
