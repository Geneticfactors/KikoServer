package com.xu.kiko.server.statistics.dto;

import java.time.LocalDate;

/**
 * 每日专注分钟数响应
 */
public record DailyFocusMinutesResponse(
        LocalDate date,
        long minutes
) {
}
