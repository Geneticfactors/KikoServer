package com.xu.kiko.server.ranking.dto;

import java.util.UUID;

/**
 * 排行榜条目响应
 *
 * @param rank 名次
 * @param userId 用户 ID
 * @param nickname 用户昵称
 * @param level 用户等级
 * @param value 排行值，专注榜为分钟数，XP 榜为总 XP
 */
public record RankingItemResponse(
        int rank,
        UUID userId,
        String nickname,
        int level,
        long value
) {
}