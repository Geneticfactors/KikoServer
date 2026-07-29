package com.xu.kiko.server.level.dto;

/**
 * 用户等级响应
 */
public record UserLevelResponse(
        long totalXp,
        int level,
        long currentLevelBaseXp,
        long nextLevelXp,
        int progressPercent
) {
}