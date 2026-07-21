package com.xu.kiko.server.statistics.dto;

import java.util.List;

/**
 * 统计汇总响应
 *
 * @param period 统计周期
 * @param totalFocusMinutes 总专注分钟数
 * @param completedFocusSessions 完成专注次数
 * @param completedTasks 完成任务数
 * @param createdTasks 创建任务数
 * @param taskCompletionRate 任务完成率百分比
 * @param streakDays 连续专注天数
 * @param dailyFocusMinutes 按天聚合的专注分钟数
 */
public record StatisticsSummaryResponse(
        String period,
        long totalFocusMinutes,
        long completedFocusSessions,
        long completedTasks,
        long createdTasks,
        int taskCompletionRate,
        int streakDays,
        List<DailyFocusMinutesResponse> dailyFocusMinutes
) {
}
