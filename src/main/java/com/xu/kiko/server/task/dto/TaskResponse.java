package com.xu.kiko.server.task.dto;

import com.xu.kiko.server.task.TaskEntity;

import java.time.Instant;
import java.util.UUID;

/**
 * 任务响应 DTO
 * 用于批量上传和增量拉取接口返回任务数据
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
public record TaskResponse(
        UUID id,
        String title,
        String note,
        String category,
        int estimatedPomodoros,
        int completedPomodoros,
        boolean completed,
        Instant createdAt,
        Instant completedAt,
        Instant updatedAt,
        Instant deletedAt
) {
    /**
     * 从任务实体创建响应 DTO
     *
     * @param task 任务实体
     * @return 任务响应 DTO
     */
    public static TaskResponse from(TaskEntity task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getNote(),
                task.getCategory(),
                task.getEstimatedPomodoros(),
                task.getCompletedPomodoros(),
                task.isCompleted(),
                task.getCreatedAt(),
                task.getCompletedAt(),
                task.getUpdatedAt(),
                task.getDeletedAt()
        );
    }
}
