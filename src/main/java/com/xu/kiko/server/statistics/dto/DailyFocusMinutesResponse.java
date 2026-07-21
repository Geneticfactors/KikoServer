package com.xu.kiko.server.statistics.dto;

import java.time.LocalDate;

/**
 * 每日专注分钟数响应
 *
 * @param date 日期
 * @param minutes 当日专注分钟数
 */
public record DailyFocusMinutesResponse(
        LocalDate date,
        long minutes
) {
}
