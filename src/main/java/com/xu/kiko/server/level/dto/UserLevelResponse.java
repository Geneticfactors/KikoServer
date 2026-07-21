package com.xu.kiko.server.level.dto;

/**
 * 用户等级响应
 *
 * @param totalXp 总经验值
 * @param level 当前等级
 * @param currentLevelBaseXp 当前等级起始经验值
 * @param nextLevelXp 下一等级经验值
 * @param progressPercent 当前等级进度百分比
 */
public record UserLevelResponse(
        long totalXp,
        int level,
        long currentLevelBaseXp,
        long nextLevelXp,
        int progressPercent
) {
}