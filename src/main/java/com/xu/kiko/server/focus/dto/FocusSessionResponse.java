package com.xu.kiko.server.focus.dto;

import com.xu.kiko.server.focus.FocusSessionEntity;

import java.time.Instant;
import java.util.UUID;

/**
 * 专注记录响应 DTO
 * 用于批量上传和增量拉取接口返回专注记录数据
 */
public record FocusSessionResponse(
        UUID id,
        UUID taskId,
        long plannedDurationSeconds,
        long focusedDurationSeconds,
        Instant startedAt,
        Instant lastStartedAt,
        Instant endedAt,
        String status,
        Instant createdAt,
        Instant updatedAt,
        Instant deletedAt
) {
    /**
     * 从专注记录实体创建响应 DTO
     */
    public static FocusSessionResponse from(FocusSessionEntity session) {
        return new FocusSessionResponse(
                session.getId(),
                session.getTaskId(),
                session.getPlannedDurationSeconds(),
                session.getFocusedDurationSeconds(),
                session.getStartedAt(),
                session.getLastStartedAt(),
                session.getEndedAt(),
                session.getStatus(),
                session.getCreatedAt(),
                session.getUpdatedAt(),
                session.getDeletedAt()
        );
    }
}
