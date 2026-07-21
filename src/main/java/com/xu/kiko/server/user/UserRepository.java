package com.xu.kiko.server.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

/**
 * 用户仓库
 * 提供 users 表的基础读写能力和邮箱查询能力
 */
public interface UserRepository extends JpaRepository<UserEntity, UUID> {
    /**
     * 根据邮箱查询用户
     *
     * @param email 邮箱
     * @return 用户实体
     */
    Optional<UserEntity> findByEmail(String email);

    /**
     * 根据结对邀请码查询用户
     *
     * @param inviteCode 结对邀请码
     * @return 用户实体
     */
    Optional<UserEntity> findByInviteCode(String inviteCode);

    /**
     * 判断邮箱是否已存在
     *
     * @param email 邮箱
     * @return 是否存在
     */
    boolean existsByEmail(String email);

    /**
     * 判断结对邀请码是否已存在
     *
     * @param inviteCode 结对邀请码
     * @return 是否存在
     */
    boolean existsByInviteCode(String inviteCode);
}