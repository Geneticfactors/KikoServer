package com.xu.kiko.server.statistics;

import com.xu.kiko.server.common.BusinessException;
import com.xu.kiko.server.common.ErrorCode;

/**
 * 统计周期
 * 定义统计 API 支持的自然时间范围
 */
public enum StatisticsPeriod {
    TODAY("today"),
    WEEK("week"),
    MONTH("month"),
    YEAR("year");

    private final String value;

    StatisticsPeriod(String value) {
        this.value = value;
    }

    public String value() {
        return value;
    }

    /**
     * 从查询参数解析统计周期
     *
     * @param rawPeriod 查询参数值
     * @return 统计周期
     */
    public static StatisticsPeriod from(String rawPeriod) {
        String normalized = rawPeriod == null || rawPeriod.isBlank()
                ? WEEK.value
                : rawPeriod.trim().toLowerCase();

        for (StatisticsPeriod period : values()) {
            if (period.value.equals(normalized)) {
                return period;
            }
        }

        throw new BusinessException(ErrorCode.INVALID_REQUEST, "period must be one of: today, week, month, year");
    }
}
