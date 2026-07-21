package com.xu.kiko.server.level;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * 用户等级仓库
 */
public interface UserLevelRepository extends JpaRepository<UserLevelEntity, UUID> {
}