package com.xu.kiko.server.focus.dto;

import com.xu.kiko.server.focus.FocusSessionEntity;

import java.time.Instant;
import java.util.UUID;

/**
 * 专注记录响应 DTO
 * 用于批量上传和增量拉取接口返回专注记录数据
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
     *
     * @param session 专注记录实体
     * @return 专注记录响应 DTO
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
