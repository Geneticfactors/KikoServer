package com.xu.kiko.server.ranking;

import com.xu.kiko.server.common.BusinessException;
import com.xu.kiko.server.common.ErrorCode;

/**
 * 排行榜周期
 */
public enum RankingPeriod {
    WEEK("week"),
    MONTH("month");

    private final String value;

    RankingPeriod(String value) {
        this.value = value;
    }

    public String value() {
        return value;
    }

    public static RankingPeriod from(String rawPeriod) {
        String normalized = rawPeriod == null || rawPeriod.isBlank()
                ? WEEK.value
                : rawPeriod.trim().toLowerCase();
        for (RankingPeriod period : values()) {
            if (period.value.equals(normalized)) {
                return period;
            }
        }
        throw new BusinessException(ErrorCode.INVALID_REQUEST, "period must be one of: week, month");
    }
}