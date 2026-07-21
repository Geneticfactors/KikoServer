package com.xu.kiko.server.ranking;

import com.xu.kiko.server.auth.CurrentUser;
import com.xu.kiko.server.common.ApiResponse;
import com.xu.kiko.server.ranking.dto.RankingResponse;
import com.xu.kiko.server.user.CurrentUserPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 排行榜控制器
 */
@RestController
public class RankingController {
    private final RankingService rankingService;

    public RankingController(RankingService rankingService) {
        this.rankingService = rankingService;
    }

    @GetMapping("/api/v1/rankings/focus")
    public ApiResponse<RankingResponse> focus(
            @CurrentUser CurrentUserPrincipal currentUser,
            @RequestParam(defaultValue = "week") String period,
            @RequestParam(defaultValue = "50") Integer limit
    ) {
        return ApiResponse.success(rankingService.focus(currentUser.id(), period, limit));
    }

    @GetMapping("/api/v1/rankings/xp")
    public ApiResponse<RankingResponse> xp(
            @CurrentUser CurrentUserPrincipal currentUser,
            @RequestParam(defaultValue = "50") Integer limit
    ) {
        return ApiResponse.success(rankingService.xp(currentUser.id(), limit));
    }
}