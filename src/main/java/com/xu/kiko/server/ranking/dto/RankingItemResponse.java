package com.xu.kiko.server.ranking.dto;

import java.util.UUID;

/**
 * 排行榜条目响应
 */
public record RankingItemResponse(
        int rank,
        UUID userId,
        String nickname,
        int level,
        long value
) {
}