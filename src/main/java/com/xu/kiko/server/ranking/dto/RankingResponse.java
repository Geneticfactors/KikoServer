package com.xu.kiko.server.ranking.dto;

import java.util.List;

/**
 * 排行榜响应
 *
 * @param period 排行周期，XP 榜固定为 all
 * @param myRank 当前用户排名
 * @param items 排行榜条目
 */
public record RankingResponse(
        String period,
        int myRank,
        List<RankingItemResponse> items
) {
}