package com.xu.kiko.server.task;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 任务仓库
 * 提供按用户隔离的任务查询和增量同步查询
 */
public interface TaskRepository extends JpaRepository<TaskEntity, UUID> {
    /**
     * 按任务 ID 和用户 ID 查询任务
     *
     * @param id 任务 ID
     * @param userId 用户 ID
     * @return 任务实体
     */
    Optional<TaskEntity> findByIdAndUserId(UUID id, UUID userId);

    /**
     * 查询用户全部任务
     *
     * @param userId 用户 ID
     * @return 按更新时间升序排列的任务列表
     */
    List<TaskEntity> findByUserIdOrderByUpdatedAtAsc(UUID userId);

    /**
     * 查询用户在指定时间后的变更任务
     *
     * @param userId 用户 ID
     * @param since 起始更新时间
     * @return 按更新时间升序排列的任务列表
     */
    List<TaskEntity> findByUserIdAndUpdatedAtAfterOrderByUpdatedAtAsc(UUID userId, Instant since);
}
