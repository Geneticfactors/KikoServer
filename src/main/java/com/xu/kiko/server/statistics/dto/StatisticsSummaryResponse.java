package com.xu.kiko.server.statistics.dto;

import java.util.List;

/**
 * 统计汇总响应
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
