package com.xu.kiko.server.focus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 专注记录仓库
 * 提供按用户隔离的专注记录查询和增量同步查询
 */
public interface FocusSessionRepository extends JpaRepository<FocusSessionEntity, UUID> {
    /**
     * 按记录 ID 和用户 ID 查询专注记录
     *
     * @param id 专注记录 ID
     * @param userId 用户 ID
     * @return 专注记录实体
     */
    Optional<FocusSessionEntity> findByIdAndUserId(UUID id, UUID userId);

    /**
     * 查询用户全部专注记录
     *
     * @param userId 用户 ID
     * @return 按更新时间升序排列的专注记录列表
     */
    List<FocusSessionEntity> findByUserIdOrderByUpdatedAtAsc(UUID userId);

    /**
     * 查询用户在指定时间后的变更专注记录
     *
     * @param userId 用户 ID
     * @param since 起始更新时间
     * @return 按更新时间升序排列的专注记录列表
     */
    List<FocusSessionEntity> findByUserIdAndUpdatedAtAfterOrderByUpdatedAtAsc(UUID userId, Instant since);

    /**
     * 查询用户指定时间范围内已完成且未删除的专注记录
     *
     * @param userId 用户 ID
     * @param status 专注状态
     * @param start 起始时间（包含）
     * @param end 结束时间（不包含）
     * @return 按开始时间升序排列的专注记录列表
     */
    List<FocusSessionEntity> findByUserIdAndDeletedAtIsNullAndStatusAndStartedAtGreaterThanEqualAndStartedAtBeforeOrderByStartedAtAsc(
            UUID userId,
            String status,
            Instant start,
            Instant end
    );

    /**
     * 查询用户指定时间前已完成且未删除的专注记录
     *
     * @param userId 用户 ID
     * @param status 专注状态
     * @param before 截止时间（不包含）
     * @return 按开始时间升序排列的专注记录列表
     */
    List<FocusSessionEntity> findByUserIdAndDeletedAtIsNullAndStatusAndStartedAtBeforeOrderByStartedAtAsc(
            UUID userId,
            String status,
            Instant before
    );
    /**
     * 查询用户已完成且未删除的全部专注记录
     *
     * @param userId 用户 ID
     * @param status 专注状态
     * @return 按开始时间升序排列的专注记录列表
     */
    List<FocusSessionEntity> findByUserIdAndDeletedAtIsNullAndStatusOrderByStartedAtAsc(
            UUID userId,
            String status
    );
}