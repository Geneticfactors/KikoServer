package com.xu.kiko.server.focus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * 专注记录数据库实体
 * 映射 focus_sessions 表，保存用户云端专注历史
 */
@Entity
@Table(name = "focus_sessions")
public class FocusSessionEntity {
    // 专注记录唯一标识，和客户端记录 ID 保持一致
    @Id
    private UUID id;

    // 所属用户 ID，用于数据隔离
    @Column(name = "user_id", nullable = false)
    private UUID userId;

    // 关联任务 ID，不强制外键，避免影响历史记录
    @Column(name = "task_id")
    private UUID taskId;

    // 计划专注时长，单位秒
    @Column(name = "planned_duration_seconds", nullable = false)
    private long plannedDurationSeconds;

    // 实际专注时长，单位秒
    @Column(name = "focused_duration_seconds", nullable = false)
    private long focusedDurationSeconds;

    // 首次开始时间
    @Column(name = "started_at", nullable = false)
    private Instant startedAt;

    // 最近一次开始时间
    @Column(name = "last_started_at")
    private Instant lastStartedAt;

    // 结束时间
    @Column(name = "ended_at")
    private Instant endedAt;

    // 专注状态
    @Column(nullable = false, length = 32)
    private String status;

    // 创建时间
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    // 更新时间，用于增量同步
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    // 软删除时间，非空表示已删除
    @Column(name = "deleted_at")
    private Instant deletedAt;

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public UUID getTaskId() {
        return taskId;
    }

    public void setTaskId(UUID taskId) {
        this.taskId = taskId;
    }

    public long getPlannedDurationSeconds() {
        return plannedDurationSeconds;
    }

    public void setPlannedDurationSeconds(long plannedDurationSeconds) {
        this.plannedDurationSeconds = plannedDurationSeconds;
    }

    public long getFocusedDurationSeconds() {
        return focusedDurationSeconds;
    }

    public void setFocusedDurationSeconds(long focusedDurationSeconds) {
        this.focusedDurationSeconds = focusedDurationSeconds;
    }

    public Instant getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(Instant startedAt) {
        this.startedAt = startedAt;
    }

    public Instant getLastStartedAt() {
        return lastStartedAt;
    }

    public void setLastStartedAt(Instant lastStartedAt) {
        this.lastStartedAt = lastStartedAt;
    }

    public Instant getEndedAt() {
        return endedAt;
    }

    public void setEndedAt(Instant endedAt) {
        this.endedAt = endedAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Instant getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(Instant deletedAt) {
        this.deletedAt = deletedAt;
    }
}
