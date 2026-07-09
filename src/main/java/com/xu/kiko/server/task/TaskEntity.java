package com.xu.kiko.server.task;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

/**
 * 任务数据库实体
 * 映射 tasks 表，保存用户云端任务数据
 */
@Entity
@Table(name = "tasks")
public class TaskEntity {
    // 任务唯一标识，和客户端任务 ID 保持一致
    @Id
    private UUID id;

    // 所属用户 ID，用于数据隔离
    @Column(name = "user_id", nullable = false)
    private UUID userId;

    // 任务标题
    @Column(nullable = false, length = 120)
    private String title;

    // 任务备注
    private String note;

    // 任务分类
    @Column(nullable = false, length = 32)
    private String category;

    // 预计番茄钟数量
    @Column(name = "estimated_pomodoros", nullable = false)
    private int estimatedPomodoros;

    // 已完成番茄钟数量
    @Column(name = "completed_pomodoros", nullable = false)
    private int completedPomodoros;

    // 是否已完成
    @Column(name = "is_completed", nullable = false)
    private boolean completed;

    // 创建时间
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    // 完成时间
    @Column(name = "completed_at")
    private Instant completedAt;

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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getEstimatedPomodoros() {
        return estimatedPomodoros;
    }

    public void setEstimatedPomodoros(int estimatedPomodoros) {
        this.estimatedPomodoros = estimatedPomodoros;
    }

    public int getCompletedPomodoros() {
        return completedPomodoros;
    }

    public void setCompletedPomodoros(int completedPomodoros) {
        this.completedPomodoros = completedPomodoros;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(Instant completedAt) {
        this.completedAt = completedAt;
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
