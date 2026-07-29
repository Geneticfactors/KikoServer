package com.xu.kiko.server.ranking.dto;

import java.util.List;

/**
 * 排行榜响应
 */
public record RankingResponse(
        String period,
        int myRank,
        List<RankingItemResponse> items
) {
}