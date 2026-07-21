package com.xu.kiko.server.pair.dto;

public record PairSummaryResponse(
        PairUserResponse partner,
        long myTodayFocusMinutes,
        long partnerTodayFocusMinutes,
        boolean bothCompletedToday,
        long weekPairFocusMinutes,
        int pairStreakDays
) {
}