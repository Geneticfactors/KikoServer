package com.xu.kiko.server.task.dto;

import com.xu.kiko.server.task.TaskEntity;

import java.time.Instant;
import java.util.UUID;

/**
 * 任务响应 DTO
 * 用于批量上传和增量拉取接口返回任务数据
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
